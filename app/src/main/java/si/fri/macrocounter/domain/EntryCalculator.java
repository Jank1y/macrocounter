package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Izračun vnosa v dnevnik: vrednost na 100 g krat količina / 100 (razdelek 6, VNOS).
 * Rezultat je zaokrožen na 0,1 (NFR-10: natančnost 0,1 g).
 */
public final class EntryCalculator {

    /** Število decimalk, na katere se zaokroži izračun vnosa. */
    public static final int RESULT_SCALE = 1;

    private EntryCalculator() {
    }

    public static boolean isQuantityValid(double quantity) {
        return quantity >= Limits.QUANTITY_MIN && quantity <= Limits.QUANTITY_MAX;
    }

    public static NutritionValues calculate(NutritionValues per100, double quantity) {
        if (!isQuantityValid(quantity)) {
            throw new IllegalArgumentException("Količina je izven območja");
        }
        return new NutritionValues(
                scale(per100.getKcal(), quantity),
                scale(per100.getProtein(), quantity),
                scale(per100.getCarbs(), quantity),
                scale(per100.getFat(), quantity));
    }

    static double scale(double valuePer100, double quantity) {
        return BigDecimal.valueOf(valuePer100)
                .multiply(BigDecimal.valueOf(quantity))
                .divide(BigDecimal.valueOf(Limits.PER_AMOUNT), RESULT_SCALE, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
