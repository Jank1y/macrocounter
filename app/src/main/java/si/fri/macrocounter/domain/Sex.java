package si.fri.macrocounter.domain;

/** Spol za Mifflin–St Jeorjevo enačbo (razdelek 8.5). */
public enum Sex {
    M("m", 5),
    Z("z", -161);

    private final String code;
    private final int bmrConstant;

    Sex(String code, int bmrConstant) {
        this.code = code;
        this.bmrConstant = bmrConstant;
    }

    public String getCode() {
        return code;
    }

    public int getBmrConstant() {
        return bmrConstant;
    }

    public static Sex fromCode(String code) {
        for (Sex s : values()) {
            if (s.code.equals(code)) {
                return s;
            }
        }
        return null;
    }
}
