package si.fri.macrocounter.data.model;

import java.util.Objects;

import si.fri.macrocounter.domain.NutritionValues;

/** Dokument {@code users/{uid}/vnosi/{vnosId}}. Ime in vrednosti so kopija ob vnosu. */
public final class DiaryEntry {

    private final String id;
    private final String date;
    private final String barcode;
    private final String name;
    private final double quantity;
    private final NutritionValues values;

    public DiaryEntry(String id, String date, String barcode, String name,
                      double quantity, NutritionValues values) {
        this.id = id;
        this.date = date;
        this.barcode = barcode;
        this.name = name;
        this.quantity = quantity;
        this.values = values;
    }

    public String getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public NutritionValues getValues() {
        return values;
    }

    /** Primerjava vsebine za DiffUtil. */
    public boolean sameContentAs(DiaryEntry other) {
        return Objects.equals(id, other.id)
                && Objects.equals(name, other.name)
                && quantity == other.quantity
                && values.getKcal() == other.values.getKcal();
    }
}
