package si.fri.macrocounter.ui.common;

import android.view.View;
import android.widget.EditText;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

/** Pomožne metode za zaslone. */
public final class Ui {

    private Ui() {
    }

    public static String text(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    public static String text(TextInputLayout layout) {
        return layout.getEditText() == null ? "" : text(layout.getEditText());
    }

    public static void clearErrors(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            layout.setError(null);
        }
    }

    public static void snackbar(View anchor, Message message) {
        Snackbar.make(anchor, message.resolve(anchor.getContext()), Snackbar.LENGTH_LONG).show();
    }

    /** Pokaže sporočilo iz dogodka, če še ni bilo prikazano. */
    public static void snackbar(View anchor, Event<Message> event) {
        if (event == null) {
            return;
        }
        Message message = event.consume();
        if (message != null) {
            snackbar(anchor, message);
        }
    }
}
