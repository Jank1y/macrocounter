package si.fri.macrocounter.ui.common;

import android.text.Editable;
import android.text.TextWatcher;

/** TextWatcher, ki ob vsaki spremembi besedila požene podano dejanje. */
public final class SimpleTextWatcher implements TextWatcher {

    private final Runnable onChanged;

    public SimpleTextWatcher(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // Dejanje se izvede šele po spremembi v afterTextChanged.
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Dejanje se izvede šele po spremembi v afterTextChanged.
    }

    @Override
    public void afterTextChanged(Editable s) {
        onChanged.run();
    }
}
