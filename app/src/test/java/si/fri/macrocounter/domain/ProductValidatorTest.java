package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.EnumSet;

public class ProductValidatorTest {

    @Test
    public void veljavenIzdelek() {
        assertTrue(ProductValidator.validate("Jogurt navadni 3,2 %", 62, 3.4, 4.7, 3.2).isEmpty());
    }

    @Test
    public void vsotaMakrohranilPresega100() {
        assertEquals(EnumSet.of(ProductValidator.Error.MACRO_SUM),
                ProductValidator.validate("Test", 100, 60, 50, 5));
    }

    @Test
    public void vsotaNatanko100JeDovoljena() {
        assertTrue(ProductValidator.validate("Test", 100, 33.3, 33.3, 33.4).isEmpty());
    }

    @Test
    public void ime() {
        assertTrue(ProductValidator.validate("", 62, 1, 1, 1).contains(ProductValidator.Error.NAME_LENGTH));
        assertTrue(ProductValidator.validate("   ", 62, 1, 1, 1).contains(ProductValidator.Error.NAME_LENGTH));
        assertTrue(ProductValidator.validate(repeat('a', 80), 62, 1, 1, 1).isEmpty());
        assertTrue(ProductValidator.validate(repeat('a', 81), 62, 1, 1, 1).contains(ProductValidator.Error.NAME_LENGTH));
    }

    @Test
    public void kalorije() {
        assertTrue(ProductValidator.validate("Test", 0, 0, 0, 0).isEmpty());
        assertTrue(ProductValidator.validate("Test", 900, 0, 0, 100).isEmpty());
        assertTrue(ProductValidator.validate("Test", 901, 0, 0, 0).contains(ProductValidator.Error.KCAL_RANGE));
        assertTrue(ProductValidator.validate("Test", -1, 0, 0, 0).contains(ProductValidator.Error.KCAL_RANGE));
    }

    @Test
    public void negativnaMakrohranila() {
        assertTrue(ProductValidator.validate("Test", 10, -1, 0, 0).contains(ProductValidator.Error.MACRO_NEGATIVE));
    }

    private static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
