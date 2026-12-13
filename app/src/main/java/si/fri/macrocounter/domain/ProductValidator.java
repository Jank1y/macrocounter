package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.util.EnumSet;

/**
 * Preverjanje izdelka (razdelek 6, IZDELEK): ime 1–80 znakov, kcal100 0–900, makrohranila
 * niso negativna in njihova vsota je največ 100 g na 100 g.
 */
public final class ProductValidator {

    public enum Error {
        NAME_LENGTH,
        KCAL_RANGE,
        MACRO_NEGATIVE,
        MACRO_SUM
    }

    private ProductValidator() {
    }

    public static EnumSet<Error> validate(String name, double kcal100,
                                          double protein100, double carbs100, double fat100) {
        EnumSet<Error> errors = EnumSet.noneOf(Error.class);
        int nameLength = name == null ? 0 : name.trim().length();
        if (nameLength < Limits.PRODUCT_NAME_MIN || nameLength > Limits.PRODUCT_NAME_MAX) {
            errors.add(Error.NAME_LENGTH);
        }
        if (!(kcal100 >= Limits.KCAL100_MIN && kcal100 <= Limits.KCAL100_MAX)) {
            errors.add(Error.KCAL_RANGE);
        }
        if (!(protein100 >= 0) || !(carbs100 >= 0) || !(fat100 >= 0)) {
            errors.add(Error.MACRO_NEGATIVE);
        } else {
            BigDecimal sum = BigDecimal.valueOf(protein100)
                    .add(BigDecimal.valueOf(carbs100))
                    .add(BigDecimal.valueOf(fat100));
            if (sum.compareTo(BigDecimal.valueOf(Limits.MACRO_SUM_MAX)) > 0) {
                errors.add(Error.MACRO_SUM);
            }
        }
        return errors;
    }
}
