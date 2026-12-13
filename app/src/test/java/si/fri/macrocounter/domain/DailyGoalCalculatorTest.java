package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.EnumSet;

public class DailyGoalCalculatorTest {

    @Test
    public void primer1_hujsanjeMoski() {
        DailyGoal goal = DailyGoalCalculator.calculate(80, 180, 22, Sex.M, ActivityLevel.ZMERNA, Goal.HUJSANJE);
        assertEquals(2003, goal.getKcal());
        assertEquals(144, goal.getProteinG());
        assertEquals(56, goal.getFatG());
        assertEquals(231, goal.getCarbsG());
        assertFalse(goal.isRaisedToMinimum());
    }

    @Test
    public void primer2_ciljZvisanNaMinimum() {
        DailyGoal goal = DailyGoalCalculator.calculate(50, 160, 30, Sex.Z, ActivityLevel.NIZKA, Goal.HUJSANJE);
        assertEquals(1200, goal.getKcal());
        assertEquals(90, goal.getProteinG());
        assertEquals(33, goal.getFatG());
        assertEquals(136, goal.getCarbsG());
        assertTrue(goal.isRaisedToMinimum());
    }

    @Test
    public void vzdrzevanjeInPridobivanje() {
        // BMR = 1820; 1820 · 1,55 = 2821; +300 = 3121.
        DailyGoal gain = DailyGoalCalculator.calculate(80, 180, 22, Sex.M, ActivityLevel.VISOKA, Goal.PRIDOBIVANJE);
        assertEquals(3121, gain.getKcal());
        // 1820 · 1,2 = 2184.
        DailyGoal keep = DailyGoalCalculator.calculate(80, 180, 22, Sex.M, ActivityLevel.NIZKA, Goal.VZDRZEVANJE);
        assertEquals(2184, keep.getKcal());
    }

    @Test
    public void zaokrozitevPolovicaNavzgor() {
        assertEquals(2003, DailyGoalCalculator.roundHalfUp(2002.5));
        assertEquals(927, DailyGoalCalculator.roundHalfUp(926.8));
        assertEquals(231, DailyGoalCalculator.roundHalfUp(230.75));
        assertEquals(56, DailyGoalCalculator.roundHalfUp(55.6));
        assertEquals(2, DailyGoalCalculator.roundHalfUp(2.4));
    }

    @Test
    public void mejeTeze() {
        assertTrue(DailyGoalCalculator.validate(20.0, 180.0, 22).contains(DailyGoalCalculator.InputError.WEIGHT));
        assertTrue(DailyGoalCalculator.validate(29.9, 180.0, 22).contains(DailyGoalCalculator.InputError.WEIGHT));
        assertTrue(DailyGoalCalculator.validate(30.0, 180.0, 22).isEmpty());
        assertTrue(DailyGoalCalculator.validate(300.0, 180.0, 22).isEmpty());
        assertTrue(DailyGoalCalculator.validate(300.1, 180.0, 22).contains(DailyGoalCalculator.InputError.WEIGHT));
    }

    @Test
    public void mejeVisine() {
        assertTrue(DailyGoalCalculator.validate(80.0, 119.0, 22).contains(DailyGoalCalculator.InputError.HEIGHT));
        assertTrue(DailyGoalCalculator.validate(80.0, 120.0, 22).isEmpty());
        assertTrue(DailyGoalCalculator.validate(80.0, 230.0, 22).isEmpty());
        assertTrue(DailyGoalCalculator.validate(80.0, 231.0, 22).contains(DailyGoalCalculator.InputError.HEIGHT));
    }

    @Test
    public void mejeStarosti() {
        assertTrue(DailyGoalCalculator.validate(80.0, 180.0, 17).contains(DailyGoalCalculator.InputError.AGE));
        assertTrue(DailyGoalCalculator.validate(80.0, 180.0, 18).isEmpty());
        assertTrue(DailyGoalCalculator.validate(80.0, 180.0, 100).isEmpty());
        assertTrue(DailyGoalCalculator.validate(80.0, 180.0, 101).contains(DailyGoalCalculator.InputError.AGE));
    }

    @Test
    public void manjkajoceVrednostiSoNapaka() {
        EnumSet<DailyGoalCalculator.InputError> errors = DailyGoalCalculator.validate(null, null, null);
        assertEquals(EnumSet.allOf(DailyGoalCalculator.InputError.class), errors);
    }

    @Test(expected = IllegalArgumentException.class)
    public void izracunZavrneVrednostIzvenObmocja() {
        DailyGoalCalculator.calculate(20, 180, 22, Sex.M, ActivityLevel.ZMERNA, Goal.HUJSANJE);
    }
}
