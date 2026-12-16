package si.fri.macrocounter.data;

import com.google.firebase.Timestamp;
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

import si.fri.macrocounter.data.model.DiaryEntry;

/** Dnevnik {@code users/{uid}/vnosi}. */
public class DiaryRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Posluša vnose za dan, urejene po času (indeks vnosi(datum, cas)). */
    public ListenerHandle observeDay(String date, Callback<List<DiaryEntry>> callback) {
        CollectionReference col = entries();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = col
                .whereEqualTo(Fields.DATE, date)
                .orderBy(Fields.TIME)
                .addSnapshotListener((query, e) -> {
                    if (e != null) {
                        callback.onError(ErrorMapper.map(e));
                        return;
                    }
                    List<DiaryEntry> list = new ArrayList<>();
                    if (query != null) {
                        for (DocumentSnapshot s : query.getDocuments()) {
                            list.add(Snapshots.entry(s));
                        }
                    }
                    callback.onSuccess(list);
                });
        return reg::remove;
    }

    /**
     * Vnosi od datuma {@code fromDate} (vključno) naprej, za zaslon »Zgodovina« (US-06).
     * Območje in razvrstitev po istem polju ne zahtevata sestavljenega indeksa.
     */
    public void loadSince(String fromDate, Callback<List<DiaryEntry>> callback) {
        CollectionReference col = entries();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.whereGreaterThanOrEqualTo(Fields.DATE, fromDate)
                .orderBy(Fields.DATE)
                .get()
                .addOnSuccessListener(query -> {
                    List<DiaryEntry> list = new ArrayList<>();
                    for (DocumentSnapshot s : query.getDocuments()) {
                        list.add(Snapshots.entry(s));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /**
     * Doda vnos. Brez povezave zapis počaka v predpomnilniku in se sinhronizira ob povezavi (NFR-09),
     * zato se {@code onSuccess} pokliče takoj.
     */
    public void add(DiaryEntry entry, Callback<Void> callback) {
        CollectionReference col = entries();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.DATE, entry.getDate());
        data.put(Fields.TIME, Timestamp.now());
        data.put(Fields.BARCODE, entry.getBarcode());
        data.put(Fields.NAME, entry.getName());
        data.put(Fields.QUANTITY, entry.getQuantity());
        data.put(Fields.KCAL, entry.getValues().getKcal());
        data.put(Fields.PROTEIN, entry.getValues().getProtein());
        data.put(Fields.CARBS, entry.getValues().getCarbs());
        data.put(Fields.FAT, entry.getValues().getFat());
        col.document().set(data)
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    public void delete(String entryId, Callback<Void> callback) {
        CollectionReference col = entries();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.document(entryId).delete()
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    private CollectionReference entries() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null
                : db.collection(Fields.USERS).document(user.getUid()).collection(Fields.ENTRIES);
    }
}
