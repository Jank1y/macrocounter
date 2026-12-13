package si.fri.macrocounter.data.model;

import java.util.Objects;

/** Dokument {@code trgovine/{trgovecUid}/ponudba/{ponudbaId}}. */
public final class Offer {

    private final String id;
    private final String barcode;
    private final String name;
    private final int priceCent;
    private final int stock;
    private final boolean active;

    public Offer(String id, String barcode, String name, int priceCent, int stock, boolean active) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;
        this.priceCent = priceCent;
        this.stock = stock;
        this.active = active;
    }

    /** ID dokumenta; {@code null} za nov izdelek v ponudbi. */
    public String getId() {
        return id;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public int getPriceCent() {
        return priceCent;
    }

    public int getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public boolean sameContentAs(Offer other) {
        return Objects.equals(id, other.id)
                && Objects.equals(barcode, other.barcode)
                && Objects.equals(name, other.name)
                && priceCent == other.priceCent
                && stock == other.stock
                && active == other.active;
    }
}
