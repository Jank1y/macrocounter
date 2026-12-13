package si.fri.macrocounter.domain;

/** Vloga računa, polje {@code users/{uid}.vloga}. */
public enum Role {
    UPORABNIK("uporabnik"),
    TRGOVEC("trgovec");

    private final String code;

    Role(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /** Vrne vlogo za kodo ali {@code null}, če koda ni znana. */
    public static Role fromCode(String code) {
        for (Role r : values()) {
            if (r.code.equals(code)) {
                return r;
            }
        }
        return null;
    }
}
