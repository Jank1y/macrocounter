package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EntryCalculatorTest {

    private static final double DELTA = 1e-9;

    @Test
    public void jogurt200g() {
        NutritionValues per100 = new NutritionValues(62, 3.4, 4.7, 3.2);
        NutritionValues entry = EntryCalculator.calculate(per100, 200);
        assertEquals(124.0, entry.getKcal(), DELTA);
        assertEquals(6.8, entry.getProtein(), DELTA);
        assertEquals(9.4, entry.getCarbs(), DELTA);
        assertEquals(6.4, entry.getFat(), DELTA);
    }

    @Test
    public void zaokrozitevNaEnoDecimalko() {
        NutritionValues per100 = new NutritionValues(62, 3.4, 4.7, 3.2);
        NutritionValues entry = EntryCalculator.calculate(per100, 33);
        // 62 · 33 / 100 = 20,46 → 20,5; 3,4 · 0,33 = 1,122 → 1,1
        assertEquals(20.5, entry.getKcal(), DELTA);
        assertEquals(1.1, entry.getProtein(), DELTA);
    }

    @Test
    public void mejeKolicine() {
        assertFalse(EntryCalculator.isQuantityValid(0));
        assertTrue(EntryCalculator.isQuantityValid(1));
        assertTrue(EntryCalculator.isQuantityValid(5000));
        assertFalse(EntryCalculator.isQuantityValid(5001));
    }

    @Test(expected = IllegalArgumentException.class)
    public void kolicinaIzvenObmocja() {
        EntryCalculator.calculate(new NutritionValues(62, 3.4, 4.7, 3.2), 5001);
    }
}
