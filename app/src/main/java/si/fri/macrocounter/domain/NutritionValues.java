package si.fri.macrocounter.domain;

/** Kalorije in makrohranila (na 100 g ali za vnos). */
public final class NutritionValues {

    private final double kcal;
    private final double protein;
    private final double carbs;
    private final double fat;

    public NutritionValues(double kcal, double protein, double carbs, double fat) {
        this.kcal = kcal;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    public double getKcal() {
        return kcal;
    }

    /** Beljakovine v g. */
    public double getProtein() {
        return protein;
    }

    /** Ogljikovi hidrati (OH) v g. */
    public double getCarbs() {
        return carbs;
    }

    /** Maščobe v g. */
    public double getFat() {
        return fat;
    }
}
