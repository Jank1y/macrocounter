package si.fri.macrocounter.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

import si.fri.macrocounter.data.model.Registration;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.DailyGoal;
import si.fri.macrocounter.domain.Role;

/** Firebase Authentication in dokument {@code users/{uid}}; ob registraciji trgovca še {@code trgovine/{uid}}. */
public class UserRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    public String currentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void signOut() {
        auth.signOut();
    }

    /** Prijava; ob uspehu vrne vlogo iz {@code users/{uid}.vloga}. */
    public void signIn(String email, String password, Callback<String> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadRole(callback))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /**
     * Ustvari račun ter v enem paketu dokument {@code users/{uid}} in pri trgovcu {@code trgovine/{uid}}.
     * Ob uspehu vrne vlogo.
     */
    public void register(Registration registration, Callback<String> callback) {
        auth.createUserWithEmailAndPassword(registration.getEmail(), registration.getPassword())
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError(AppError.UNKNOWN);
                        return;
                    }
                    String uid = user.getUid();
                    WriteBatch batch = db.batch();

                    Map<String, Object> userDoc = new HashMap<>();
                    userDoc.put(Fields.UID, uid);
                    userDoc.put(Fields.ROLE, registration.getRole());
                    userDoc.put(Fields.EMAIL, registration.getEmail());
                    userDoc.put(Fields.NAME, registration.getName());
                    userDoc.put(Fields.SUBSCRIPTION, Fields.SUBSCRIPTION_FREE);
                    batch.set(db.collection(Fields.USERS).document(uid), userDoc);

                    if (Role.TRGOVEC.getCode().equals(registration.getRole())) {
                        Map<String, Object> shopDoc = new HashMap<>();
                        shopDoc.put(Fields.SHOP_NAME, registration.getShopName());
                        shopDoc.put(Fields.SHOP_ADDRESS, registration.getShopAddress());
                        shopDoc.put(Fields.PICKUP, registration.isPickup());
                        shopDoc.put(Fields.DELIVERY, registration.isDelivery());
                        batch.set(db.collection(Fields.SHOPS).document(uid), shopDoc);
                    }

                    batch.commit()
                            .addOnSuccessListener(v -> callback.onSuccess(registration.getRole()))
                            .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Vloga prijavljenega uporabnika. Brez povezave se prebere iz predpomnilnika. */
    public void loadRole(Callback<String> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        ref.get()
                .addOnSuccessListener(snapshot -> {
                    String role = snapshot.exists() ? snapshot.getString(Fields.ROLE) : null;
                    if (role == null) {
                        callback.onError(AppError.NOT_FOUND);
                    } else {
                        callback.onSuccess(role);
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    public void loadProfile(Callback<UserProfile> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        ref.get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        callback.onSuccess(Snapshots.profile(snapshot));
                    } else {
                        callback.onError(AppError.NOT_FOUND);
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Posluša spremembe profila (npr. nov dnevni cilj na zaslonu »Domov«). */
    public ListenerHandle observeProfile(Callback<UserProfile> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return () -> { };
        }
        ListenerRegistration registration = ref.addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                callback.onError(ErrorMapper.map(e));
            } else if (snapshot != null && snapshot.exists()) {
                callback.onSuccess(Snapshots.profile(snapshot));
            }
        });
        return registration::remove;
    }

    /**
     * Shrani vhode profila in izračunani dnevni cilj. Zapis gre najprej v lokalni predpomnilnik,
     * zato se {@code onSuccess} pokliče takoj, morebitna napaka strežnika pa pozneje prek {@code onError}.
     */
    public void saveProfile(double weightKg, double heightCm, int age, String sex, String activity,
                            String goal, DailyGoal dailyGoal, Callback<Void> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(Fields.WEIGHT, weightKg);
        data.put(Fields.HEIGHT, heightCm);
        data.put(Fields.AGE, age);
        data.put(Fields.SEX, sex);
        data.put(Fields.ACTIVITY, activity);
        data.put(Fields.GOAL, goal);
        data.put(Fields.GOAL_KCAL, dailyGoal.getKcal());
        data.put(Fields.GOAL_PROTEIN, dailyGoal.getProteinG());
        data.put(Fields.GOAL_FAT, dailyGoal.getFatG());
        data.put(Fields.GOAL_CARBS, dailyGoal.getCarbsG());
        ref.set(data, SetOptions.merge())
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
        callback.onSuccess(null);
    }

    private DocumentReference userDoc() {
        String uid = currentUid();
        return uid == null ? null : db.collection(Fields.USERS).document(uid);
    }
}
