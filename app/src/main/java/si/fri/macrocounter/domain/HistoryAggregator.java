package si.fri.macrocounter.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Seštevki po dnevih za zaslon »Zgodovina« (US-06). */
public final class HistoryAggregator {

    private HistoryAggregator() {
    }

    /**
     * Za vsak dan od {@code today - (days - 1)} do {@code today} sešteje vrednosti vnosov.
     * Dnevi brez vnosov so v seznamu z ničlami. Najnovejši dan je prvi.
     *
     * @param dates  datumi vnosov v obliki {@code yyyy-MM-dd}, enako dolg seznam kot {@code values}
     * @param values hranilne vrednosti posameznih vnosov
     */
    public static List<DayTotals> lastDays(List<String> dates, List<NutritionValues> values,
                                           LocalDate today, int days) {
        Map<String, List<NutritionValues>> byDate = new HashMap<>();
        for (int i = 0; i < dates.size(); i++) {
            byDate.computeIfAbsent(dates.get(i), k -> new ArrayList<>()).add(values.get(i));
        }
        List<DayTotals> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = today.minusDays(i);
            List<NutritionValues> dayEntries = byDate.get(Dates.format(date));
            if (dayEntries == null) {
                result.add(new DayTotals(date, new NutritionValues(0, 0, 0, 0), false));
            } else {
                result.add(new DayTotals(date, DailySummary.of(null, dayEntries).getTotals(), true));
            }
        }
        return result;
    }

    /** Isti seznam v obratnem vrstnem redu (najstarejši dan prvi), npr. za graf. */
    public static List<DayTotals> oldestFirst(List<DayTotals> newestFirst) {
        List<DayTotals> copy = new ArrayList<>(newestFirst);
        Collections.reverse(copy);
        return copy;
    }
}
