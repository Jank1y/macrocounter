package si.fri.macrocounter.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import si.fri.macrocounter.data.model.ConfirmOutcome;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.data.model.OrderLine;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.OrderStatus;

/**
 * Nakupovalni seznam {@code users/{uid}/seznam} in naročila {@code narocila}.
 * Oddaja in potrditev naročila tečeta v transakcijah (razdelka 8.2 in 8.3).
 */
public class OrderRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null : user.getUid();
    }

    // ---------- Nakupovalni seznam (US-07) ----------

    public ListenerHandle observeShoppingList(Callback<List<ListItem>> callback) {
        CollectionReference col = shoppingList();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = col.orderBy(Fields.NAME).addSnapshotListener((query, e) -> {
            if (e != null) {
                callback.onError(ErrorMapper.map(e));
                return;
            }
            List<ListItem> list = new ArrayList<>();
            if (query != null) {
                for (DocumentSnapshot s : query.getDocuments()) {
                    list.add(Snapshots.listItem(s));
                }
            }
            callback.onSuccess(list);
        });
        return reg::remove;
    }

    public void loadShoppingList(Callback<List<ListItem>> callback) {
        CollectionReference col = shoppingList();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.orderBy(Fields.NAME).get()
                .addOnSuccessListener(query -> {
                    List<ListItem> list = new ArrayList<>();
                    for (DocumentSnapshot s : query.getDocuments()) {
                        list.add(Snapshots.listItem(s));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Nastavi postavko; ID dokumenta je črtna koda, zato je za izdelek največ ena postavka. */
    public void setListItem(ListItem item, Callback<Void> callback) {
        CollectionReference col = shoppingList();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.BARCODE, item.getBarcode());
        data.put(Fields.NAME, item.getName());
        data.put(Fields.PIECES, item.getPieces());
        col.document(item.getBarcode()).set(data)
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    public void removeListItem(String barcode, Callback<Void> callback) {
        CollectionReference col = shoppingList();
        if (col == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        col.document(barcode).delete()
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    // ---------- Oddaja naročila (US-08, razdelek 8.2) ----------

    /**
     * V transakciji ponovno prebere ponudbo za vsako postavko in preveri, da je aktivna,
     * da je cena enaka in da zaloga zadošča. Če je vse v redu, ustvari naročilo s statusom »novo«.
     * Zaloga se pri oddaji ne zmanjša. Če se je ponudba spremenila, vrne {@link AppError#OFFER_CHANGED}.
     *
     * @param draft naročilo brez ID-ja; {@code status} in časa nastavi repozitorij
     */
    public void submitOrder(Order draft, Callback<String> callback) {
        DocumentReference orderRef = db.collection(Fields.ORDERS).document();
        db.runTransaction((Transaction.Function<Boolean>) transaction -> {
            for (OrderLine line : draft.getLines()) {
                DocumentSnapshot offer = transaction.get(offerRef(draft.getMerchantUid(), line.getOfferId()));
                boolean unchanged = offer.exists()
                        && Snapshots.bool(offer, Fields.ACTIVE)
                        && line.getBarcode().equals(offer.getString(Fields.BARCODE))
                        && Snapshots.integer(offer, Fields.PRICE_CENT) == line.getPriceCent()
                        && Snapshots.integer(offer, Fields.STOCK) >= line.getPieces();
                if (!unchanged) {
                    return Boolean.FALSE;
                }
            }
            transaction.set(orderRef, orderData(draft));
            return Boolean.TRUE;
        }).addOnSuccessListener(created -> {
            if (Boolean.TRUE.equals(created)) {
                callback.onSuccess(orderRef.getId());
            } else {
                callback.onError(AppError.OFFER_CHANGED);
            }
        }).addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    private Map<String, Object> orderData(Order draft) {
        List<Map<String, Object>> lines = new ArrayList<>();
        for (OrderLine line : draft.getLines()) {
            Map<String, Object> m = new HashMap<>();
            m.put(Fields.OFFER_ID, line.getOfferId());
            m.put(Fields.BARCODE, line.getBarcode());
            m.put(Fields.OFFER_NAME, line.getName());
            m.put(Fields.PRICE_CENT, line.getPriceCent());
            m.put(Fields.PIECES, line.getPieces());
            lines.add(m);
        }
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.USER_UID, draft.getUserUid());
        data.put(Fields.MERCHANT_UID, draft.getMerchantUid());
        data.put(Fields.CUSTOMER_NAME, draft.getCustomerName());
        data.put(Fields.SHOP_NAME_COPY, draft.getShopName());
        data.put(Fields.METHOD, draft.getMethod());
        if (DeliveryMethod.DOSTAVA.getCode().equals(draft.getMethod())) {
            data.put(Fields.DELIVERY_ADDRESS, draft.getDeliveryAddress());
        }
        data.put(Fields.TERM_DATE, draft.getTermDate());
        data.put(Fields.STATUS, OrderStatus.NOVO.getCode());
        data.put(Fields.LINES, lines);
        data.put(Fields.TOTAL_CENT, draft.getTotalCent());
        data.put(Fields.CREATED, FieldValue.serverTimestamp());
        data.put(Fields.UPDATED, FieldValue.serverTimestamp());
        return data;
    }

    /** Naročila prijavljenega uporabnika, najnovejša najprej (samo branje, brez poslušanja). */
    public void loadMyOrders(Callback<List<Order>> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        db.collection(Fields.ORDERS)
                .whereEqualTo(Fields.USER_UID, uid)
                .orderBy(Fields.CREATED, Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> callback.onSuccess(toOrders(query.getDocuments())))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Naročila prijavljenega uporabnika s sprotnim osveževanjem statusa (US-11). */
    public ListenerHandle observeMyOrders(Callback<List<Order>> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = db.collection(Fields.ORDERS)
                .whereEqualTo(Fields.USER_UID, uid)
                .orderBy(Fields.CREATED, Query.Direction.DESCENDING)
                .addSnapshotListener((query, e) -> {
                    if (e != null) {
                        callback.onError(ErrorMapper.map(e));
                        return;
                    }
                    callback.onSuccess(query == null ? new ArrayList<Order>() : toOrders(query.getDocuments()));
                });
        return reg::remove;
    }

    /**
     * Uporabnik prekliče naročilo v statusu »novo« (US-11). Pravila Firestora dovolijo samo ta prehod;
     * če je trgovec naročilo medtem potrdil, zapis zavrnejo in se sporoči napaka dovoljenja.
     */
    public void cancelOrder(String orderId, Callback<Void> callback) {
        db.collection(Fields.ORDERS).document(orderId)
                .update(Fields.STATUS, OrderStatus.PREKLICANO.getCode(),
                        Fields.UPDATED, FieldValue.serverTimestamp())
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    // ---------- Obdelava naročil trgovca (US-10, razdelek 8.3) ----------

    public ListenerHandle observeMerchantOrders(Callback<List<Order>> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration reg = db.collection(Fields.ORDERS)
                .whereEqualTo(Fields.MERCHANT_UID, uid)
                .orderBy(Fields.CREATED, Query.Direction.DESCENDING)
                .addSnapshotListener((query, e) -> {
                    if (e != null) {
                        callback.onError(ErrorMapper.map(e));
                        return;
                    }
                    callback.onSuccess(query == null ? new ArrayList<Order>() : toOrders(query.getDocuments()));
                });
        return reg::remove;
    }

    /**
     * Potrditev v transakciji: prebere naročilo in ponudbo za vse postavke. Če je zaloge dovolj,
     * jo zmanjša in nastavi status »potrjeno«; sicer ne zapiše ničesar in vrne postavko, ki je ni dovolj.
     */
    public void confirmOrder(String orderId, Callback<ConfirmOutcome> callback) {
        DocumentReference orderRef = db.collection(Fields.ORDERS).document(orderId);
        db.runTransaction((Transaction.Function<ConfirmOutcome>) transaction -> {
            DocumentSnapshot order = transaction.get(orderRef);
            if (!OrderStatus.NOVO.getCode().equals(order.getString(Fields.STATUS))) {
                return ConfirmOutcome.statusChanged();
            }
            String merchantUid = order.getString(Fields.MERCHANT_UID);
            List<OrderLine> lines = Snapshots.orderLines(order);
            List<DocumentSnapshot> offers = new ArrayList<>();
            for (OrderLine line : lines) {
                offers.add(transaction.get(offerRef(merchantUid, line.getOfferId())));
            }
            for (int i = 0; i < lines.size(); i++) {
                DocumentSnapshot offer = offers.get(i);
                int stock = offer.exists() ? Snapshots.integer(offer, Fields.STOCK) : 0;
                OrderLine line = lines.get(i);
                if (stock < line.getPieces()) {
                    return ConfirmOutcome.insufficientStock(line.getName(), stock, line.getPieces());
                }
            }
            for (int i = 0; i < lines.size(); i++) {
                DocumentSnapshot offer = offers.get(i);
                int stock = Snapshots.integer(offer, Fields.STOCK);
                transaction.update(offer.getReference(), Fields.STOCK, stock - lines.get(i).getPieces());
            }
            transaction.update(orderRef,
                    Fields.STATUS, OrderStatus.POTRJENO.getCode(),
                    Fields.UPDATED, FieldValue.serverTimestamp());
            return ConfirmOutcome.confirmed();
        }).addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Navadna posodobitev statusa za zavrnitev, »Pripravljeno« in »Prevzeto/Dostavljeno«. */
    public void updateStatus(String orderId, OrderStatus status, Callback<Void> callback) {
        db.collection(Fields.ORDERS).document(orderId)
                .update(Fields.STATUS, status.getCode(), Fields.UPDATED, FieldValue.serverTimestamp())
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    private static List<Order> toOrders(List<DocumentSnapshot> docs) {
        List<Order> list = new ArrayList<>();
        for (DocumentSnapshot s : docs) {
            list.add(Snapshots.order(s));
        }
        return list;
    }

    private DocumentReference offerRef(String merchantUid, String offerId) {
        return db.collection(Fields.SHOPS).document(merchantUid).collection(Fields.OFFERS).document(offerId);
    }

    private CollectionReference shoppingList() {
        String uid = currentUid();
        return uid == null ? null
                : db.collection(Fields.USERS).document(uid).collection(Fields.LIST);
    }
}
