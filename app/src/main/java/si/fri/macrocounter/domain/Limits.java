package si.fri.macrocounter.domain;

/**
 * Vse meje vnosov iz specifikacije na enem mestu.
 */
public final class Limits {

    private Limits() {
    }

    /** US-01, NFR-05: najmanjša dolžina gesla. */
    public static final int PASSWORD_MIN_LENGTH = 8;

    /** Razdelek 8.5: meje vhodov za izračun dnevnega cilja. */
    public static final int WEIGHT_MIN_KG = 30;
    public static final int WEIGHT_MAX_KG = 300;
    public static final int HEIGHT_MIN_CM = 120;
    public static final int HEIGHT_MAX_CM = 230;
    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 100;

    /** Razdelek 8.5: spodnja meja dnevnega cilja. */
    public static final int MIN_DAILY_KCAL = 1200;

    /** US-05: količina vnosa v g ali ml. */
    public static final int QUANTITY_MIN = 1;
    public static final int QUANTITY_MAX = 5000;

    /** Razdelek 6, IZDELEK. Hranilne vrednosti so podane na 100 g ali 100 ml. */
    public static final int PER_AMOUNT = 100;
    public static final int PRODUCT_NAME_MIN = 1;
    public static final int PRODUCT_NAME_MAX = 80;
    public static final int KCAL100_MIN = 0;
    public static final int KCAL100_MAX = 900;
    public static final int MACRO_SUM_MAX = 100;

    /** Razdelek 6, SEZNAM_POSTAVKA: število kosov. */
    public static final int LIST_PIECES_MIN = 1;
    public static final int LIST_PIECES_MAX = 99;

    /** Razdelek 6, PONUDBA: zaloga je 0 ali več, cena več kot 0. */
    public static final int OFFER_STOCK_MIN = 0;
    public static final int OFFER_PRICE_MIN_EXCLUSIVE_CENT = 0;
}
