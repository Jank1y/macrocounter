package si.fri.macrocounter.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import si.fri.macrocounter.data.model.Product;

/** Uporabnikova baza izdelkov {@code users/{uid}/izdelki/{crtnaKoda}}. */
public class ProductRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Vrne izdelek ali {@code null}, če ga v bazi ni. Brez povezave bere iz predpomnilnika. */
    public void get(String barcode, Callback<Product> callback) {
        CollectionReference col = products();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.document(barcode).get()
                .addOnSuccessListener(s -> callback.onSuccess(s.exists() ? Snapshots.product(s) : null))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    public ListenerHandle observe(String barcode, Callback<Product> callback) {
        CollectionReference col = products();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = col.document(barcode).addSnapshotListener((s, e) -> {
            if (e != null) {
                callback.onError(ErrorMapper.map(e));
            } else if (s != null) {
                callback.onSuccess(s.exists() ? Snapshots.product(s) : null);
            }
        });
        return reg::remove;
    }

    public void loadAll(Callback<List<Product>> callback) {
        CollectionReference col = products();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.orderBy(Fields.NAME).get()
                .addOnSuccessListener(query -> {
                    List<Product> list = new ArrayList<>();
                    for (DocumentSnapshot s : query.getDocuments()) {
                        list.add(Snapshots.product(s));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /**
     * Shrani nov ali popravljen izdelek. Obstoječi vnosi v dnevniku imajo svojo kopijo vrednosti,
     * zato jih popravek ne spremeni (US-03). {@code onSuccess} se pokliče takoj po lokalnem zapisu.
     */
    public void save(Product product, Callback<Void> callback) {
        CollectionReference col = products();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.BARCODE, product.getBarcode());
        data.put(Fields.NAME, product.getName());
        data.put(Fields.KCAL100, product.getKcal100());
        data.put(Fields.PROTEIN100, product.getProtein100());
        data.put(Fields.CARBS100, product.getCarbs100());
        data.put(Fields.FAT100, product.getFat100());
        data.put(Fields.UNIT, product.getUnit());
        col.document(product.getBarcode()).set(data)
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    private CollectionReference products() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null
                : db.collection(Fields.USERS).document(user.getUid()).collection(Fields.PRODUCTS);
    }
}
