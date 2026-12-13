package si.fri.macrocounter.domain;

/**
 * Preverjanje črtne kode EAN-13, EAN-8, UPC-A ali UPC-E: dolžina 8, 12 ali 13 števk in kontrolna številka.
 */
public final class BarcodeValidator {

    public static final int LENGTH_8 = 8;
    public static final int LENGTH_UPC_A = 12;
    public static final int LENGTH_EAN_13 = 13;

    private static final int MODULUS = 10;
    private static final int ODD_WEIGHT = 3;
    private static final int EVEN_WEIGHT = 1;
    /** Dolžina UPC-E brez kontrolne številke (številski sistem + 6 števk). */
    private static final int UPC_E_BODY_LENGTH = 7;

    private BarcodeValidator() {
    }

    public static boolean isValid(String code) {
        if (code == null) {
            return false;
        }
        int length = code.length();
        if (length != LENGTH_8 && length != LENGTH_UPC_A && length != LENGTH_EAN_13) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            char c = code.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        if (hasValidCheckDigit(code)) {
            // EAN-13, UPC-A in EAN-8 uporabljajo isti izračun mod 10 z utežmi 3 in 1.
            return true;
        }
        return length == LENGTH_8 && isValidUpcE(code);
    }

    /**
     * Kontrolna številka mod 10: od desne proti levi (brez kontrolne števke) izmenično uteži 3 in 1.
     */
    static boolean hasValidCheckDigit(String digits) {
        int sum = 0;
        int weight = ODD_WEIGHT;
        for (int i = digits.length() - 2; i >= 0; i--) {
            sum += digit(digits, i) * weight;
            weight = weight == ODD_WEIGHT ? EVEN_WEIGHT : ODD_WEIGHT;
        }
        int check = (MODULUS - sum % MODULUS) % MODULUS;
        return check == digit(digits, digits.length() - 1);
    }

    /** UPC-E: kontrolna številka se izračuna na razširjeni kodi UPC-A. */
    static boolean isValidUpcE(String code) {
        int numberSystem = digit(code, 0);
        if (numberSystem != 0 && numberSystem != 1) {
            return false;
        }
        String expanded = expandUpcE(code.substring(0, UPC_E_BODY_LENGTH));
        return hasValidCheckDigit(expanded + code.charAt(UPC_E_BODY_LENGTH));
    }

    /**
     * Razširi UPC-E (številski sistem in 6 števk) v 11 števk UPC-A brez kontrolne številke.
     */
    static String expandUpcE(String body) {
        char ns = body.charAt(0);
        String d = body.substring(1);
        char last = d.charAt(5);
        switch (last) {
            case '0':
            case '1':
            case '2':
                return ns + d.substring(0, 2) + last + "0000" + d.substring(2, 5);
            case '3':
                return ns + d.substring(0, 3) + "00000" + d.substring(3, 5);
            case '4':
                return ns + d.substring(0, 4) + "00000" + d.charAt(4);
            default:
                return ns + d.substring(0, 5) + "0000" + last;
        }
    }

    private static int digit(String s, int index) {
        return s.charAt(index) - '0';
    }
}
