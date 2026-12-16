package si.fri.macrocounter.data;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import si.fri.macrocounter.domain.Subscription;
import si.fri.macrocounter.domain.SubscriptionPlan;

/** Naročnina Premium v dokumentu {@code users/{uid}} (polji {@code narocnina} in {@code narocninaDo}). */
public class SubscriptionRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Prebere stanje naročnine. Če je Premium potekel, se v dokumentu status vrne na »brezplačna«
     * (scenarij »Potek naročnine«).
     */
    public void load(Callback<Subscription> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        ref.get().addOnSuccessListener(snapshot -> {
            String status = snapshot.getString(Fields.SUBSCRIPTION);
            Timestamp until = snapshot.getTimestamp(Fields.SUBSCRIPTION_UNTIL);
            Subscription subscription = Subscription.fromStored(
                    status, until == null ? null : toLocalDate(until.toDate()), LocalDate.now());
            if (!subscription.isPremium() && Fields.SUBSCRIPTION_PREMIUM.equals(status)) {
                ref.update(Fields.SUBSCRIPTION, Fields.SUBSCRIPTION_FREE,
                        Fields.SUBSCRIPTION_UNTIL, FieldValue.delete());
            }
            callback.onSuccess(subscription);
        }).addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Aktivira Premium za izbrani paket od danes naprej. Plačilo je simulirano v domeni. */
    public void activate(SubscriptionPlan plan, Callback<Subscription> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        LocalDate until = Subscription.endDate(LocalDate.now(), plan);
        Date untilDate = Date.from(until.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
        ref.update(Fields.SUBSCRIPTION, Fields.SUBSCRIPTION_PREMIUM,
                Fields.SUBSCRIPTION_UNTIL, new Timestamp(untilDate))
                .addOnSuccessListener(v -> callback.onSuccess(Subscription.premiumUntil(until)))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    /** Prekliče naročnino; uporabnik takoj preide na brezplačno različico. */
    public void cancel(Callback<Void> callback) {
        DocumentReference ref = userDoc();
        if (ref == null) {
            callback.onError(AppError.NOT_FOUND);
            return;
        }
        ref.update(Fields.SUBSCRIPTION, Fields.SUBSCRIPTION_FREE,
                Fields.SUBSCRIPTION_UNTIL, FieldValue.delete())
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMapper.map(e)));
    }

    private static LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private DocumentReference userDoc() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null : db.collection(Fields.USERS).document(user.getUid());
    }
}
