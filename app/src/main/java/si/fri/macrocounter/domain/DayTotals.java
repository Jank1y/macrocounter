package si.fri.macrocounter.domain;

import java.time.LocalDate;

/** Seštevek vnosov za en dan (US-06). */
public final class DayTotals {

    private final LocalDate date;
    private final NutritionValues totals;
    private final boolean hasEntries;

    public DayTotals(LocalDate date, NutritionValues totals, boolean hasEntries) {
        this.date = date;
        this.totals = totals;
        this.hasEntries = hasEntries;
    }

    public LocalDate getDate() {
        return date;
    }

    public NutritionValues getTotals() {
        return totals;
    }

    public boolean hasEntries() {
        return hasEntries;
    }
}
