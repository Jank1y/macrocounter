package si.fri.macrocounter.data.model;

import si.fri.macrocounter.domain.NutritionValues;

/** Dokument {@code users/{uid}/izdelki/{crtnaKoda}}. */
public final class Product {

    public static final String UNIT_G = "g";
    public static final String UNIT_ML = "ml";

    private final String barcode;
    private final String name;
    private final double kcal100;
    private final double protein100;
    private final double carbs100;
    private final double fat100;
    private final String unit;

    public Product(String barcode, String name, double kcal100, double protein100,
                   double carbs100, double fat100, String unit) {
        this.barcode = barcode;
        this.name = name;
        this.kcal100 = kcal100;
        this.protein100 = protein100;
        this.carbs100 = carbs100;
        this.fat100 = fat100;
        this.unit = unit;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public double getKcal100() {
        return kcal100;
    }

    public double getProtein100() {
        return protein100;
    }

    public double getCarbs100() {
        return carbs100;
    }

    public double getFat100() {
        return fat100;
    }

    public String getUnit() {
        return unit;
    }

    public NutritionValues getPer100() {
        return new NutritionValues(kcal100, protein100, carbs100, fat100);
    }
}
