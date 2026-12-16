package si.fri.macrocounter.data;

/** Imena zbirk in polj v Firestoru (razdelek 6 specifikacije). */
public final class Fields {

    private Fields() {
    }

    // Zbirke
    public static final String USERS = "users";
    public static final String PRODUCTS = "izdelki";
    public static final String ENTRIES = "vnosi";
    public static final String LIST = "seznam";
    public static final String SHOPS = "trgovine";
    public static final String OFFERS = "ponudba";
    public static final String ORDERS = "narocila";

    // users/{uid}
    public static final String UID = "uid";
    public static final String ROLE = "vloga";
    public static final String EMAIL = "email";
    public static final String NAME = "ime";
    public static final String WEIGHT = "tezaKg";
    public static final String HEIGHT = "visinaCm";
    public static final String AGE = "starost";
    public static final String SEX = "spol";
    public static final String ACTIVITY = "aktivnost";
    public static final String GOAL = "cilj";
    public static final String GOAL_KCAL = "ciljKcal";
    public static final String GOAL_PROTEIN = "ciljBeljakovine";
    public static final String GOAL_FAT = "ciljMascobe";
    public static final String GOAL_CARBS = "ciljOh";
    public static final String SUBSCRIPTION = "narocnina";
    public static final String SUBSCRIPTION_FREE = "brezplacna";
    public static final String SUBSCRIPTION_PREMIUM = "premium";
    public static final String SUBSCRIPTION_UNTIL = "narocninaDo";

    // izdelki
    public static final String BARCODE = "crtnaKoda";
    public static final String KCAL100 = "kcal100";
    public static final String PROTEIN100 = "beljakovine100";
    public static final String CARBS100 = "oh100";
    public static final String FAT100 = "mascobe100";
    public static final String UNIT = "enota";

    // vnosi
    public static final String DATE = "datum";
    public static final String TIME = "cas";
    public static final String QUANTITY = "kolicina";
    public static final String KCAL = "kcal";
    public static final String PROTEIN = "beljakovine";
    public static final String CARBS = "oh";
    public static final String FAT = "mascobe";

    // seznam
    public static final String PIECES = "kosov";

    // trgovine
    public static final String SHOP_NAME = "naziv";
    public static final String SHOP_ADDRESS = "naslov";
    public static final String PICKUP = "prevzem";
    public static final String DELIVERY = "dostava";

    // ponudba
    public static final String OFFER_ID = "ponudbaId";
    public static final String OFFER_NAME = "naziv";
    public static final String PRICE_CENT = "cenaCent";
    public static final String STOCK = "zaloga";
    public static final String ACTIVE = "aktivna";

    // narocila
    public static final String USER_UID = "uporabnikUid";
    public static final String MERCHANT_UID = "trgovecUid";
    public static final String CUSTOMER_NAME = "kupecIme";
    public static final String SHOP_NAME_COPY = "trgovinaNaziv";
    public static final String METHOD = "nacin";
    public static final String DELIVERY_ADDRESS = "naslovDostave";
    public static final String TERM_DATE = "terminDatum";
    public static final String STATUS = "status";
    public static final String LINES = "postavke";
    public static final String TOTAL_CENT = "skupajCent";
    public static final String CREATED = "ustvarjeno";
    public static final String UPDATED = "posodobljeno";
}
