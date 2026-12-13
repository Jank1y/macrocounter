package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class MoneyAndSummaryTest {

    @Test
    public void cene() {
        assertEquals(Integer.valueOf(89), Money.parseCents("0,89"));
        assertEquals(Integer.valueOf(249), Money.parseCents("2.49"));
        assertEquals(Integer.valueOf(0), Money.parseCents("0"));
        assertNull(Money.parseCents("abc"));
        assertEquals("6,05 €", Money.format(605));
        assertEquals("0,89 €", Money.format(89));
        assertEquals("0,89", Money.toEuroInput(89));
    }

    @Test
    public void decimalke() {
        assertEquals("6,8", Decimals.format1(6.8));
        assertEquals("124", Decimals.format1(124.0));
        assertEquals("100", Decimals.format1(100.0));
        assertEquals(Double.valueOf(80.5), Decimals.parseDouble("80,5"));
        assertEquals(Integer.valueOf(-1), Decimals.parseInt("-1"));
        assertNull(Decimals.parseInt("1,5"));
    }

    @Test
    public void presezenDnevniCilj() {
        DailySummary summary = DailySummary.of(2003, Arrays.asList(
                new NutritionValues(1950, 0, 0, 0),
                new NutritionValues(124, 6.8, 9.4, 6.4)));
        assertTrue(summary.isOverGoal());
        assertEquals(71, summary.getSurplusKcal());
        assertEquals(0, summary.getRemainingKcal());
    }

    @Test
    public void preostanekInIzbris() {
        DailySummary withEntry = DailySummary.of(2003, Collections.singletonList(
                new NutritionValues(124, 6.8, 9.4, 6.4)));
        assertFalse(withEntry.isOverGoal());
        assertEquals(1879, withEntry.getRemainingKcal());
        assertEquals(124, withEntry.getConsumedKcal());
        assertEquals(6.8, withEntry.getTotals().getProtein(), 1e-9);

        DailySummary afterDelete = DailySummary.of(2003, Collections.<NutritionValues>emptyList());
        assertEquals(0, afterDelete.getConsumedKcal());
        assertEquals(2003, afterDelete.getRemainingKcal());
    }
}
