package si.fri.macrocounter.data.model;

/** Izid transakcije potrditve naročila (razdelek 8.3). */
public final class ConfirmOutcome {

    public enum Type {
        CONFIRMED,
        INSUFFICIENT_STOCK,
        STATUS_CHANGED
    }

    private final Type type;
    private final String productName;
    private final int available;
    private final int requested;

    private ConfirmOutcome(Type type, String productName, int available, int requested) {
        this.type = type;
        this.productName = productName;
        this.available = available;
        this.requested = requested;
    }

    public static ConfirmOutcome confirmed() {
        return new ConfirmOutcome(Type.CONFIRMED, null, 0, 0);
    }

    public static ConfirmOutcome insufficientStock(String productName, int available, int requested) {
        return new ConfirmOutcome(Type.INSUFFICIENT_STOCK, productName, available, requested);
    }

    /** Naročilo med tem ni bilo več v statusu »novo«. */
    public static ConfirmOutcome statusChanged() {
        return new ConfirmOutcome(Type.STATUS_CHANGED, null, 0, 0);
    }

    public Type getType() {
        return type;
    }

    public String getProductName() {
        return productName;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}
