package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Branje in prikaz decimalnih števil z decimalno vejico. */
public final class Decimals {

    private Decimals() {
    }

    /** Prebere število z vejico ali piko. Vrne {@code null}, če besedilo ni število. */
    public static BigDecimal parseBig(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.trim().replace(',', '.');
        if (normalized.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseDouble(String text) {
        BigDecimal value = parseBig(text);
        return value == null ? null : value.doubleValue();
    }

    /** Celo število; decimalni zapis ali neveljavno besedilo vrne {@code null}. */
    public static Integer parseInt(String text) {
        BigDecimal value = parseBig(text);
        if (value == null) {
            return null;
        }
        try {
            return value.intValueExact();
        } catch (ArithmeticException e) {
            return null;
        }
    }

    /** Prikaz na največ eno decimalko: 6.8 → »6,8«, 124.0 → »124«. */
    public static String format1(double value) {
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
                .replace('.', ',');
    }
}
