package si.fri.macrocounter.data.model;

import java.util.Objects;

/** Dokument {@code users/{uid}/seznam/{crtnaKoda}}. */
public final class ListItem {

    private final String barcode;
    private final String name;
    private final int pieces;

    public ListItem(String barcode, String name, int pieces) {
        this.barcode = barcode;
        this.name = name;
        this.pieces = pieces;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public int getPieces() {
        return pieces;
    }

    public boolean sameContentAs(ListItem other) {
        return Objects.equals(barcode, other.barcode)
                && Objects.equals(name, other.name)
                && pieces == other.pieces;
    }
}
