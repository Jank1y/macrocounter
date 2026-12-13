package si.fri.macrocounter.data;

/** Ročaj za odjavo poslušalca sprememb, da ViewModel ne uporablja Firebase razredov. */
public interface ListenerHandle {
    void remove();
}
