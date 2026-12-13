package si.fri.macrocounter.data.model;

/** Dokument {@code users/{uid}}. Neobvezna polja so {@code null}, dokler profil ni izpolnjen. */
public final class UserProfile {

    private final String uid;
    private final String role;
    private final String email;
    private final String name;
    private final Double weightKg;
    private final Double heightCm;
    private final Integer age;
    private final String sex;
    private final String activity;
    private final String goal;
    private final Integer goalKcal;
    private final Integer goalProtein;
    private final Integer goalFat;
    private final Integer goalCarbs;

    public UserProfile(String uid, String role, String email, String name,
                       Double weightKg, Double heightCm, Integer age,
                       String sex, String activity, String goal,
                       Integer goalKcal, Integer goalProtein, Integer goalFat, Integer goalCarbs) {
        this.uid = uid;
        this.role = role;
        this.email = email;
        this.name = name;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.age = age;
        this.sex = sex;
        this.activity = activity;
        this.goal = goal;
        this.goalKcal = goalKcal;
        this.goalProtein = goalProtein;
        this.goalFat = goalFat;
        this.goalCarbs = goalCarbs;
    }

    public String getUid() {
        return uid;
    }

    public String getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public Integer getAge() {
        return age;
    }

    public String getSex() {
        return sex;
    }

    public String getActivity() {
        return activity;
    }

    public String getGoal() {
        return goal;
    }

    public Integer getGoalKcal() {
        return goalKcal;
    }

    public Integer getGoalProtein() {
        return goalProtein;
    }

    public Integer getGoalFat() {
        return goalFat;
    }

    public Integer getGoalCarbs() {
        return goalCarbs;
    }
}
