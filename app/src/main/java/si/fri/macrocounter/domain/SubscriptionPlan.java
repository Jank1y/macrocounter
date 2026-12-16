package si.fri.macrocounter.domain;

/** Paket naročnine Premium (US-12): cena v centih in trajanje v dneh. */
public enum SubscriptionPlan {
    MESECNA("mesecna", 299, 30),
    LETNA("letna", 2499, 365);

    private final String code;
    private final int priceCent;
    private final int days;

    SubscriptionPlan(String code, int priceCent, int days) {
        this.code = code;
        this.priceCent = priceCent;
        this.days = days;
    }

    public String getCode() {
        return code;
    }

    public int getPriceCent() {
        return priceCent;
    }

    public int getDays() {
        return days;
    }
}
