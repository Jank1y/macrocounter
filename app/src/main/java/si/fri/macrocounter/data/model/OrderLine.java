package si.fri.macrocounter.data.model;

/** Postavka naročila: objekt v polju {@code postavke}. */
public final class OrderLine {

    private final String offerId;
    private final String barcode;
    private final String name;
    private final int priceCent;
    private final int pieces;

    public OrderLine(String offerId, String barcode, String name, int priceCent, int pieces) {
        this.offerId = offerId;
        this.barcode = barcode;
        this.name = name;
        this.priceCent = priceCent;
        this.pieces = pieces;
    }

    public String getOfferId() {
        return offerId;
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

    public int getPieces() {
        return pieces;
    }
}
