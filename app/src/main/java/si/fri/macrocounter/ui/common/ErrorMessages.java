package si.fri.macrocounter.ui.common;

import androidx.annotation.StringRes;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.domain.Limits;

/** Besedila napak iz razdelkov 7.1 in 7.2. */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    @StringRes
    public static int of(AppError error) {
        switch (error) {
            case WRONG_CREDENTIALS:
                return R.string.err_wrong_credentials;
            case EMAIL_TAKEN:
                return R.string.err_email_taken;
            case WEAK_PASSWORD:
                return R.string.err_password_short;
            case NETWORK:
                return R.string.err_network;
            case PERMISSION_DENIED:
                return R.string.err_permission;
            case RESOURCE_EXHAUSTED:
                return R.string.err_exhausted;
            case OFFER_CHANGED:
                return R.string.err_offer_changed;
            default:
                return R.string.err_unknown;
        }
    }

    /** Argumenti za oblikovanje besedila ({@code err_password_short} potrebuje dolžino). */
    public static Object[] args(AppError error) {
        if (error == AppError.WEAK_PASSWORD) {
            return new Object[]{Limits.PASSWORD_MIN_LENGTH};
        }
        return new Object[0];
    }
}
