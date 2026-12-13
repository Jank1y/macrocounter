package si.fri.macrocounter.ui.common;

import android.content.Context;

import androidx.annotation.StringRes;

import si.fri.macrocounter.data.AppError;

/** Besedilo iz strings.xml z argumenti, ki ga ViewModel pošlje zaslonu. */
public final class Message {

    @StringRes
    private final int resId;
    private final Object[] args;

    public Message(@StringRes int resId, Object... args) {
        this.resId = resId;
        this.args = args;
    }

    public static Message of(AppError error) {
        return new Message(ErrorMessages.of(error), ErrorMessages.args(error));
    }

    public String resolve(Context context) {
        return context.getString(resId, args);
    }
}
