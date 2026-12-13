package si.fri.macrocounter.domain;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BarcodeValidatorTest {

    @Test
    public void veljavneKodeIzSpecifikacije() {
        assertTrue(BarcodeValidator.isValid("3838847012347"));
        assertTrue(BarcodeValidator.isValid("3831002003105"));
        assertTrue(BarcodeValidator.isValid("3835001234560"));
    }

    @Test
    public void napacnaKontrolnaStevilka() {
        assertFalse(BarcodeValidator.isValid("3838847012340"));
    }

    @Test
    public void ean8() {
        assertTrue(BarcodeValidator.isValid("96385074"));
        assertFalse(BarcodeValidator.isValid("96385075"));
    }

    @Test
    public void upcA() {
        assertTrue(BarcodeValidator.isValid("036000291452"));
        assertFalse(BarcodeValidator.isValid("036000291453"));
    }

    @Test
    public void upcE() {
        assertEquals("04210000526", BarcodeValidator.expandUpcE("0425261"));
        assertTrue(BarcodeValidator.isValid("04252614"));
        assertFalse(BarcodeValidator.isValid("04252615"));
    }

    @Test
    public void napacnaDolzinaInZnaki() {
        assertFalse(BarcodeValidator.isValid(null));
        assertFalse(BarcodeValidator.isValid(""));
        assertFalse(BarcodeValidator.isValid("383884701234"));
        assertFalse(BarcodeValidator.isValid("38388470123470"));
        assertFalse(BarcodeValidator.isValid("38388470123a7"));
    }
}
