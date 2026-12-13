package si.fri.macrocounter.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.data.model.Shop;

/** Trgovine {@code trgovine/{trgovecUid}} in ponudba {@code trgovine/{trgovecUid}/ponudba}. */
public class ShopRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void loadShop(String merchantUid, Callback<Shop> callback) {
        db.collection(Fields.SHOPS).document(merchantUid).get()
                .addOnSuccessListener(s -> {
                    if (s.exists()) {
                        callback.onSuccess(Snapshots.shop(s));
                    } else {
                        callback.onError(AppError.NOT_FOUND);
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    public void loadAllShops(Callback<List<Shop>> callback) {
        db.collection(Fields.SHOPS).orderBy(Fields.SHOP_NAME).get()
                .addOnSuccessListener(query -> {
                    List<Shop> list = new ArrayList<>();
                    for (DocumentSnapshot s : query.getDocuments()) {
                        list.add(Snapshots.shop(s));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Aktivna ponudba trgovca (za zaslon »Naročilo«). Neaktivni izdelki se ne prikažejo (US-09). */
    public void loadActiveOffers(String merchantUid, Callback<List<Offer>> callback) {
        offers(merchantUid).whereEqualTo(Fields.ACTIVE, true).get()
                .addOnSuccessListener(query -> {
                    List<Offer> list = new ArrayList<>();
                    for (DocumentSnapshot s : query.getDocuments()) {
                        list.add(Snapshots.offer(s));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Vsa ponudba prijavljenega trgovca, vključno z neaktivnimi izdelki. */
    public ListenerHandle observeOwnOffers(Callback<List<Offer>> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = offers(uid).orderBy(Fields.OFFER_NAME)
                .addSnapshotListener((query, e) -> {
                    if (e != null) {
                        callback.onError(ErrorMapper.map(e));
                        return;
                    }
                    List<Offer> list = new ArrayList<>();
                    if (query != null) {
                        for (DocumentSnapshot s : query.getDocuments()) {
                            list.add(Snapshots.offer(s));
                        }
                    }
                    callback.onSuccess(list);
                });
        return reg::remove;
    }

    public void loadOwnOffer(String offerId, Callback<Offer> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        offers(uid).document(offerId).get()
                .addOnSuccessListener(s -> {
                    if (s.exists()) {
                        callback.onSuccess(Snapshots.offer(s));
                    } else {
                        callback.onError(AppError.NOT_FOUND);
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Ali je v ponudbi prijavljenega trgovca že izdelek s to črtno kodo (US-09). */
    public void isBarcodeInOwnOffer(String barcode, Callback<Boolean> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        offers(uid).whereEqualTo(Fields.BARCODE, barcode).limit(1).get()
                .addOnSuccessListener(query -> callback.onSuccess(!query.isEmpty()))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /**
     * Shrani izdelek v ponudbo. Nov izdelek ({@code id == null}) dobi samodejni ID.
     * {@code onSuccess} se pokliče takoj po lokalnem zapisu.
     */
    public void saveOwnOffer(Offer offer, Callback<Void> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        DocumentReference ref = offer.getId() == null
                ? offers(uid).document()
                : offers(uid).document(offer.getId());
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.OFFER_ID, ref.getId());
        data.put(Fields.BARCODE, offer.getBarcode());
        data.put(Fields.OFFER_NAME, offer.getName());
        data.put(Fields.PRICE_CENT, offer.getPriceCent());
        data.put(Fields.STOCK, offer.getStock());
        data.put(Fields.ACTIVE, offer.isActive());
        ref.set(data, SetOptions.merge())
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    private CollectionReference offers(String merchantUid) {
        return db.collection(Fields.SHOPS).document(merchantUid).collection(Fields.OFFERS);
    }
}
