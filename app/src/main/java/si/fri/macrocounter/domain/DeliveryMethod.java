package si.fri.macrocounter.domain;

/** Način naročila, polje {@code narocila/{id}.nacin}. */
public enum DeliveryMethod {
    PREVZEM("prevzem"),
    DOSTAVA("dostava");

    private final String code;

    DeliveryMethod(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static DeliveryMethod fromCode(String code) {
        for (DeliveryMethod m : values()) {
            if (m.code.equals(code)) {
                return m;
            }
        }
        return null;
    }
}
