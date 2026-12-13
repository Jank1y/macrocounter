package si.fri.macrocounter.domain;

/** Izhod algoritma 8.5: dnevni cilj kalorij in makrohranil. */
public final class DailyGoal {

    private final int kcal;
    private final int proteinG;
    private final int fatG;
    private final int carbsG;
    private final boolean raisedToMinimum;

    public DailyGoal(int kcal, int proteinG, int fatG, int carbsG, boolean raisedToMinimum) {
        this.kcal = kcal;
        this.proteinG = proteinG;
        this.fatG = fatG;
        this.carbsG = carbsG;
        this.raisedToMinimum = raisedToMinimum;
    }

    public int getKcal() {
        return kcal;
    }

    public int getProteinG() {
        return proteinG;
    }

    public int getFatG() {
        return fatG;
    }

    public int getCarbsG() {
        return carbsG;
    }

    /** Ali je bil izračunani cilj zvišan na {@link Limits#MIN_DAILY_KCAL}. */
    public boolean isRaisedToMinimum() {
        return raisedToMinimum;
    }
}
