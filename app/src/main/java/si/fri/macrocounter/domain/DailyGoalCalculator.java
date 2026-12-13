package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumSet;

/**
 * Algoritem 8.5: dnevni cilj kalorij in makrohranil po Mifflin–St Jeorjevi enačbi.
 */
public final class DailyGoalCalculator {

    /** Koeficienti enačbe BMR = 10 · teža + 6,25 · višina − 5 · starost + konstanta spola. */
    public static final double BMR_WEIGHT_FACTOR = 10.0;
    public static final double BMR_HEIGHT_FACTOR = 6.25;
    public static final double BMR_AGE_FACTOR = 5.0;

    /** Beljakovine 1,8 g na kg telesne teže. */
    public static final double PROTEIN_G_PER_KG = 1.8;
    /** Maščobe prispevajo 25 % kalorij. */
    public static final double FAT_ENERGY_SHARE = 0.25;

    public static final int KCAL_PER_G_PROTEIN = 4;
    public static final int KCAL_PER_G_CARBS = 4;
    public static final int KCAL_PER_G_FAT = 9;

    /** Vhod, ki je izven dovoljenega območja. */
    public enum InputError {
        WEIGHT, HEIGHT, AGE
    }

    private DailyGoalCalculator() {
    }

    /**
     * Preveri meje vhodov. {@code null} pomeni manjkajočo ali neberljivo vrednost in je napaka.
     */
    public static EnumSet<InputError> validate(Double weightKg, Double heightCm, Integer age) {
        EnumSet<InputError> errors = EnumSet.noneOf(InputError.class);
        if (weightKg == null || !(weightKg >= Limits.WEIGHT_MIN_KG && weightKg <= Limits.WEIGHT_MAX_KG)) {
            errors.add(InputError.WEIGHT);
        }
        if (heightCm == null || !(heightCm >= Limits.HEIGHT_MIN_CM && heightCm <= Limits.HEIGHT_MAX_CM)) {
            errors.add(InputError.HEIGHT);
        }
        if (age == null || age < Limits.AGE_MIN || age > Limits.AGE_MAX) {
            errors.add(InputError.AGE);
        }
        return errors;
    }

    /**
     * Izračuna dnevni cilj. Vrednosti izven območij se zavrnejo z {@link IllegalArgumentException}.
     */
    public static DailyGoal calculate(double weightKg, double heightCm, int age,
                                      Sex sex, ActivityLevel activity, Goal goal) {
        if (!validate(weightKg, heightCm, age).isEmpty()) {
            throw new IllegalArgumentException("Vhod je izven dovoljenega območja");
        }
        if (sex == null || activity == null || goal == null) {
            throw new IllegalArgumentException("Spol, aktivnost in cilj so obvezni");
        }
        double bmr = BMR_WEIGHT_FACTOR * weightKg
                + BMR_HEIGHT_FACTOR * heightCm
                - BMR_AGE_FACTOR * age
                + sex.getBmrConstant();
        long rawKcal = roundHalfUp(bmr * activity.getFactor() + goal.getAdjustmentKcal());
        boolean raised = rawKcal < Limits.MIN_DAILY_KCAL;
        int kcal = raised ? Limits.MIN_DAILY_KCAL : (int) rawKcal;

        int protein = (int) roundHalfUp(PROTEIN_G_PER_KG * weightKg);
        int fat = (int) roundHalfUp(FAT_ENERGY_SHARE * kcal / KCAL_PER_G_FAT);
        int carbs = (int) roundHalfUp(
                (kcal - KCAL_PER_G_PROTEIN * protein - KCAL_PER_G_FAT * fat) / (double) KCAL_PER_G_CARBS);
        if (carbs < 0) {
            carbs = 0;
        }
        return new DailyGoal(kcal, protein, fat, carbs, raised);
    }

    /** {@code zaokroži}: na najbližje celo število, polovica navzgor. */
    public static long roundHalfUp(double value) {
        return BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).longValue();
    }
}
