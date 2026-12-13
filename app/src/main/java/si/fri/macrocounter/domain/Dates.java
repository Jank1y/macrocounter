package si.fri.macrocounter.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Datumi v obliki {@code yyyy-MM-dd} po lokalnem času naprave. */
public final class Dates {

    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Dates() {
    }

    public static String today() {
        return format(LocalDate.now());
    }

    public static String format(LocalDate date) {
        return date.format(FORMAT);
    }
}
