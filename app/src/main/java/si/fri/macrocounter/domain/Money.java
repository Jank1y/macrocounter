package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Cene so v centih ({@code int}); prikaz »0,89 €«. */
public final class Money {

    public static final int CENTS_PER_EURO = 100;
    private static final int CENT_DIGITS = 2;

    private Money() {
    }

    /**
     * Pretvori besedilo v evrih (z vejico ali piko) v cente. Vrne {@code null}, če besedilo ni število.
     */
    public static Integer parseCents(String euros) {
        BigDecimal value = Decimals.parseBig(euros);
        if (value == null) {
            return null;
        }
        return value.multiply(BigDecimal.valueOf(CENTS_PER_EURO))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
    }

    /** Za obrazec: 89 → »0,89«. */
    public static String toEuroInput(int cents) {
        return BigDecimal.valueOf(cents)
                .divide(BigDecimal.valueOf(CENTS_PER_EURO), CENT_DIGITS, RoundingMode.UNNECESSARY)
                .toPlainString()
                .replace('.', ',');
    }

    /** 605 → »6,05 €«. */
    public static String format(int cents) {
        return toEuroInput(cents) + " €";
    }
}
