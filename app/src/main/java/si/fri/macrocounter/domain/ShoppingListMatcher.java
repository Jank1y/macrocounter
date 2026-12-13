package si.fri.macrocounter.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Algoritem 8.6: ujemanje nakupovalnega seznama s ponudbo izbranega trgovca.
 */
public final class ShoppingListMatcher {

    private ShoppingListMatcher() {
    }

    /** Postavka nakupovalnega seznama. */
    public static final class ListLine {
        private final String barcode;
        private final String name;
        private final int pieces;

        public ListLine(String barcode, String name, int pieces) {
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
    }

    /** Izdelek iz ponudbe trgovca. */
    public static final class OfferLine {
        private final String offerId;
        private final String barcode;
        private final String name;
        private final int priceCent;
        private final int stock;
        private final boolean active;

        public OfferLine(String offerId, String barcode, String name, int priceCent, int stock, boolean active) {
            this.offerId = offerId;
            this.barcode = barcode;
            this.name = name;
            this.priceCent = priceCent;
            this.stock = stock;
            this.active = active;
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

        public int getStock() {
            return stock;
        }

        public boolean isActive() {
            return active;
        }
    }

    /** Oznaka postavke: »v ponudbi«, »Na voljo samo n« ali »ni v ponudbi«. */
    public enum Label {
        IN_OFFER,
        ONLY_AVAILABLE,
        NOT_IN_OFFER
    }

    /** Rezultat ujemanja ene postavke. */
    public static final class MatchedLine {
        private final ListLine listLine;
        private final OfferLine offer;
        private final int orderedPieces;
        private final Label label;

        MatchedLine(ListLine listLine, OfferLine offer, int orderedPieces, Label label) {
            this.listLine = listLine;
            this.offer = offer;
            this.orderedPieces = orderedPieces;
            this.label = label;
        }

        public ListLine getListLine() {
            return listLine;
        }

        /** Ujeta ponudba ali {@code null}, če je ni. */
        public OfferLine getOffer() {
            return offer;
        }

        /** {@code narocenoKosov}. */
        public int getOrderedPieces() {
            return orderedPieces;
        }

        public Label getLabel() {
            return label;
        }

        /** Za oznako »Na voljo samo n«: n je zaloga. */
        public int getAvailable() {
            return offer == null ? 0 : offer.getStock();
        }

        public boolean isOrdered() {
            return label != Label.NOT_IN_OFFER;
        }

        public int getLineTotalCent() {
            return isOrdered() ? orderedPieces * offer.getPriceCent() : 0;
        }
    }

    /** Rezultat ujemanja celotnega seznama. */
    public static final class Result {
        private final List<MatchedLine> lines;
        private final int totalCent;

        Result(List<MatchedLine> lines, int totalCent) {
            this.lines = Collections.unmodifiableList(lines);
            this.totalCent = totalCent;
        }

        public List<MatchedLine> getLines() {
            return lines;
        }

        /** {@code skupajCent}. */
        public int getTotalCent() {
            return totalCent;
        }

        public List<MatchedLine> getOrderedLines() {
            List<MatchedLine> ordered = new ArrayList<>();
            for (MatchedLine line : lines) {
                if (line.isOrdered()) {
                    ordered.add(line);
                }
            }
            return ordered;
        }

        /** Če ni nobene naročene postavke, je oddaja onemogočena (US-08). */
        public boolean hasOrderedLines() {
            return !getOrderedLines().isEmpty();
        }
    }

    public static Result match(List<ListLine> list, List<OfferLine> offers) {
        Map<String, OfferLine> activeByBarcode = new HashMap<>();
        for (OfferLine offer : offers) {
            if (offer.isActive() && !activeByBarcode.containsKey(offer.getBarcode())) {
                activeByBarcode.put(offer.getBarcode(), offer);
            }
        }
        List<MatchedLine> result = new ArrayList<>();
        int total = 0;
        for (ListLine line : list) {
            OfferLine offer = activeByBarcode.get(line.getBarcode());
            if (offer == null) {
                result.add(new MatchedLine(line, null, 0, Label.NOT_IN_OFFER));
                continue;
            }
            int ordered = Math.min(line.getPieces(), offer.getStock());
            Label label;
            if (ordered <= 0) {
                ordered = 0;
                label = Label.NOT_IN_OFFER;
            } else if (ordered < line.getPieces()) {
                label = Label.ONLY_AVAILABLE;
            } else {
                label = Label.IN_OFFER;
            }
            MatchedLine matched = new MatchedLine(line, offer, ordered, label);
            total += matched.getLineTotalCent();
            result.add(matched);
        }
        return new Result(result, total);
    }
}
