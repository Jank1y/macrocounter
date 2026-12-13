package si.fri.macrocounter.ui.common;

/** Enkratni dogodek v LiveData (sporočilo, navigacija), ki se po obdelavi ne ponovi. */
public class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** Vrne vsebino ob prvem klicu, nato {@code null}. */
    public T consume() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
