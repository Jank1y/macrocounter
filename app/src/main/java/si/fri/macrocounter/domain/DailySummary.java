package si.fri.macrocounter.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Dnevni seštevek za zaslon »Domov«: zaužito, preostanek ali presežek glede na dnevni cilj (US-05).
 */
public final class DailySummary {

    private final NutritionValues totals;
    private final Integer goalKcal;

    private DailySummary(NutritionValues totals, Integer goalKcal) {
        this.totals = totals;
        this.goalKcal = goalKcal;
    }

    /**
     * @param goalKcal dnevni cilj ali {@code null}, če profil še ni izpolnjen
     * @param entries  vrednosti današnjih vnosov
     */
    public static DailySummary of(Integer goalKcal, List<NutritionValues> entries) {
        BigDecimal kcal = BigDecimal.ZERO;
        BigDecimal protein = BigDecimal.ZERO;
        BigDecimal carbs = BigDecimal.ZERO;
        BigDecimal fat = BigDecimal.ZERO;
        for (NutritionValues e : entries) {
            kcal = kcal.add(BigDecimal.valueOf(e.getKcal()));
            protein = protein.add(BigDecimal.valueOf(e.getProtein()));
            carbs = carbs.add(BigDecimal.valueOf(e.getCarbs()));
            fat = fat.add(BigDecimal.valueOf(e.getFat()));
        }
        NutritionValues totals = new NutritionValues(
                round1(kcal), round1(protein), round1(carbs), round1(fat));
        return new DailySummary(totals, goalKcal);
    }

    private static double round1(BigDecimal value) {
        return value.setScale(EntryCalculator.RESULT_SCALE, RoundingMode.HALF_UP).doubleValue();
    }

    public NutritionValues getTotals() {
        return totals;
    }

    public Integer getGoalKcal() {
        return goalKcal;
    }

    public boolean hasGoal() {
        return goalKcal != null;
    }

    /** Zaužite kalorije, zaokrožene na celo število. */
    public int getConsumedKcal() {
        return (int) DailyGoalCalculator.roundHalfUp(totals.getKcal());
    }

    /** Ali je dnevni cilj presežen. */
    public boolean isOverGoal() {
        return hasGoal() && getConsumedKcal() > goalKcal;
    }

    /** Preostanek do cilja (0, če je cilj presežen). */
    public int getRemainingKcal() {
        return hasGoal() ? Math.max(0, goalKcal - getConsumedKcal()) : 0;
    }

    /** Presežek nad ciljem (0, če cilj ni presežen). */
    public int getSurplusKcal() {
        return hasGoal() ? Math.max(0, getConsumedKcal() - goalKcal) : 0;
    }
}
