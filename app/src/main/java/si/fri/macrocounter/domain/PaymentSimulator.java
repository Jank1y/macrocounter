package si.fri.macrocounter.domain;

/**
 * Simulirano plačilo s kartico (US-12). Denar se ne prenese, številka kartice se ne shrani.
 * Veljavna testna številka (16 števk, Luhn) je odobrena, razen 4000 0000 0000 0002, ki je zavrnjena.
 */
public final class PaymentSimulator {

    public static final String DECLINED_CARD = "4000000000000002";

    public enum Result {
        APPROVED, DECLINED, INVALID
    }

    private PaymentSimulator() {
    }

    public static Result charge(String cardNumber) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("[ -]", "");
        if (!digits.matches("\\d{16}") || !passesLuhn(digits)) {
            return Result.INVALID;
        }
        return DECLINED_CARD.equals(digits) ? Result.DECLINED : Result.APPROVED;
    }

    /** Luhnov preizkus kontrolne števke. */
    static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
