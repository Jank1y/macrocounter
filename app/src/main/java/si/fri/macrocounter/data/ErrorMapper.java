package si.fri.macrocounter.data;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Pretvori izjeme Firebase v {@link AppError} po tabelah napak v razdelkih 7.1 in 7.2. */
final class ErrorMapper {

    private ErrorMapper() {
    }

    static AppError map(Exception e) {
        // FirebaseAuthWeakPasswordException je podrazred InvalidCredentials, zato je prvi.
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return AppError.WEAK_PASSWORD;
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return AppError.EMAIL_TAKEN;
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            return AppError.WRONG_CREDENTIALS;
        }
        if (e instanceof FirebaseNetworkException) {
            return AppError.NETWORK;
        }
        if (e instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) e).getCode()) {
                case PERMISSION_DENIED:
                    return AppError.PERMISSION_DENIED;
                case UNAVAILABLE:
                    return AppError.NETWORK;
                case RESOURCE_EXHAUSTED:
                    return AppError.RESOURCE_EXHAUSTED;
                case ABORTED:
                case FAILED_PRECONDITION:
                    return AppError.OFFER_CHANGED;
                case NOT_FOUND:
                    return AppError.NOT_FOUND;
                default:
                    return AppError.UNKNOWN;
            }
        }
        return AppError.UNKNOWN;
    }
}
