package si.fri.macrocounter.domain;

/** Prilagoditev cilja v kcal iz razdelka 8.5. */
public enum Goal {
    HUJSANJE("hujsanje", -500),
    VZDRZEVANJE("vzdrzevanje", 0),
    PRIDOBIVANJE("pridobivanje", 300);

    private final String code;
    private final int adjustmentKcal;

    Goal(String code, int adjustmentKcal) {
        this.code = code;
        this.adjustmentKcal = adjustmentKcal;
    }

    public String getCode() {
        return code;
    }

    public int getAdjustmentKcal() {
        return adjustmentKcal;
    }

    public static Goal fromCode(String code) {
        for (Goal g : values()) {
            if (g.code.equals(code)) {
                return g;
            }
        }
        return null;
    }
}
