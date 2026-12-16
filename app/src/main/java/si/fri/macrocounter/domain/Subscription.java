package si.fri.macrocounter.domain;

import java.time.LocalDate;

/** Stanje naročnine uporabnika (US-12). Naročnina velja do vključno datuma poteka. */
public final class Subscription {

    public static final Subscription FREE = new Subscription(false, null);

    private final boolean premium;
    private final LocalDate until;

    private Subscription(boolean premium, LocalDate until) {
        this.premium = premium;
        this.until = until;
    }

    public static Subscription premiumUntil(LocalDate until) {
        return new Subscription(true, until);
    }

    /**
     * Stanje iz shranjenih polj. Premium brez datuma ali s pretečenim datumom je »brezplačna«.
     *
     * @param status  vrednost polja {@code narocnina}
     * @param until   vrednost polja {@code narocninaDo} ali {@code null}
     * @param today   današnji datum
     */
    public static Subscription fromStored(String status, LocalDate until, LocalDate today) {
        if ("premium".equals(status) && until != null && !until.isBefore(today)) {
            return premiumUntil(until);
        }
        return FREE;
    }

    /** Datum poteka naročnine, sklenjene na dan {@code start}. */
    public static LocalDate endDate(LocalDate start, SubscriptionPlan plan) {
        return start.plusDays(plan.getDays());
    }

    public boolean isPremium() {
        return premium;
    }

    public LocalDate getUntil() {
        return until;
    }
}
