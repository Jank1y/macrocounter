package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class SubscriptionAndHistoryTest {

    @Test
    public void testCardIsApproved() {
        assertEquals(PaymentSimulator.Result.APPROVED, PaymentSimulator.charge("4242 4242 4242 4242"));
    }

    @Test
    public void declineCardIsDeclined() {
        assertEquals(PaymentSimulator.Result.DECLINED, PaymentSimulator.charge("4000 0000 0000 0002"));
    }

    @Test
    public void badCardNumbersAreInvalid() {
        assertEquals(PaymentSimulator.Result.INVALID, PaymentSimulator.charge(""));
        assertEquals(PaymentSimulator.Result.INVALID, PaymentSimulator.charge(null));
        assertEquals(PaymentSimulator.Result.INVALID, PaymentSimulator.charge("4242 4242 4242 4243"));
        assertEquals(PaymentSimulator.Result.INVALID, PaymentSimulator.charge("4242 4242"));
    }

    @Test
    public void monthlyPlanEndsAfter30Days() {
        assertEquals(LocalDate.of(2027, 1, 11),
                Subscription.endDate(LocalDate.of(2026, 12, 12), SubscriptionPlan.MESECNA));
    }

    @Test
    public void expiredPremiumIsFree() {
        LocalDate today = LocalDate.of(2026, 12, 12);
        assertFalse(Subscription.fromStored("premium", today.minusDays(1), today).isPremium());
        assertTrue(Subscription.fromStored("premium", today, today).isPremium());
        assertFalse(Subscription.fromStored("brezplacna", today.plusDays(5), today).isPremium());
        assertFalse(Subscription.fromStored("premium", null, today).isPremium());
    }

    @Test
    public void historyListsEveryDayAndSumsEntries() {
        LocalDate today = LocalDate.of(2026, 12, 12);
        List<String> dates = Arrays.asList("2026-12-12", "2026-12-12", "2026-12-10");
        List<NutritionValues> values = Arrays.asList(
                new NutritionValues(100, 5, 10, 2),
                new NutritionValues(50.5, 1, 2, 3),
                new NutritionValues(300, 20, 30, 10));
        List<DayTotals> days = HistoryAggregator.lastDays(dates, values, today, 7);

        assertEquals(7, days.size());
        assertEquals(today, days.get(0).getDate());
        assertEquals(150.5, days.get(0).getTotals().getKcal(), 0.001);
        assertTrue(days.get(0).hasEntries());
        assertFalse(days.get(1).hasEntries());
        assertEquals(0, days.get(1).getTotals().getKcal(), 0.001);
        assertEquals(300, days.get(2).getTotals().getKcal(), 0.001);
        assertEquals(today.minusDays(6), days.get(6).getDate());
    }
}
