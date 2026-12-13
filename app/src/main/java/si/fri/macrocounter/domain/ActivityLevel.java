package si.fri.macrocounter.domain;

/** Faktorji aktivnosti iz razdelka 8.5. */
public enum ActivityLevel {
    NIZKA("nizka", 1.2),
    ZMERNA("zmerna", 1.375),
    VISOKA("visoka", 1.55);

    private final String code;
    private final double factor;

    ActivityLevel(String code, double factor) {
        this.code = code;
        this.factor = factor;
    }

    public String getCode() {
        return code;
    }

    public double getFactor() {
        return factor;
    }

    public static ActivityLevel fromCode(String code) {
        for (ActivityLevel a : values()) {
            if (a.code.equals(code)) {
                return a;
            }
        }
        return null;
    }
}
