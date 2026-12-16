package si.fri.macrocounter.ui.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.EnumSet;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.ActivityLevel;
import si.fri.macrocounter.domain.DailyGoal;
import si.fri.macrocounter.domain.DailyGoalCalculator;
import si.fri.macrocounter.domain.DailyGoalCalculator.InputError;
import si.fri.macrocounter.domain.Goal;
import si.fri.macrocounter.domain.Sex;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Profil in dnevni cilj (US-02). */
public class ProfileViewModel extends ViewModel {

    private final UserRepository repository = new UserRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<UserProfile>> loadedProfile = new MutableLiveData<>();
    private final MutableLiveData<DailyGoal> dailyGoal = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> accountDeleted = new MutableLiveData<>();
    private boolean loadStarted;

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    /** Shranjen profil za izpolnitev obrazca (enkrat). */
    public LiveData<Event<UserProfile>> getLoadedProfile() {
        return loadedProfile;
    }

    public LiveData<DailyGoal> getDailyGoal() {
        return dailyGoal;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** Sproži se, ko je račun izbrisan in je treba odpreti prijavo (US-13). */
    public LiveData<Event<Boolean>> getAccountDeleted() {
        return accountDeleted;
    }

    /** Izbris računa po ponovni potrditvi z geslom (US-13). */
    public void deleteAccount(String password) {
        if (password == null || password.isEmpty()) {
            message.setValue(new Event<>(new Message(R.string.err_wrong_password)));
            return;
        }
        loading.setValue(true);
        repository.deleteAccount(password, new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                loading.setValue(false);
                accountDeleted.setValue(new Event<>(Boolean.TRUE));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(error == AppError.WRONG_CREDENTIALS
                        ? new Message(R.string.err_wrong_password)
                        : Message.of(error)));
            }
        });
    }

    public void load() {
        if (loadStarted) {
            return;
        }
        loadStarted = true;
        loading.setValue(true);
        repository.loadProfile(new Callback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                loading.setValue(false);
                loadedProfile.setValue(new Event<>(profile));
                preview(profile.getWeightKg(), profile.getHeightCm(), profile.getAge(),
                        Sex.fromCode(profile.getSex()),
                        ActivityLevel.fromCode(profile.getActivity()),
                        Goal.fromCode(profile.getGoal()));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    /** Sproten izračun cilja, ko so vsi vhodi veljavni (napak ne prikazuje). */
    public void preview(Double weightKg, Double heightCm, Integer age, Sex sex, ActivityLevel activity, Goal goal) {
        if (sex == null || activity == null || goal == null
                || !DailyGoalCalculator.validate(weightKg, heightCm, age).isEmpty()) {
            return;
        }
        dailyGoal.setValue(DailyGoalCalculator.calculate(weightKg, heightCm, age, sex, activity, goal));
    }

    /**
     * Preveri vhode, izračuna cilj in shrani profil. Vrne napake vhodov; ob napaki se profil ne shrani.
     */
    public EnumSet<InputError> save(Double weightKg, Double heightCm, Integer age,
                                    Sex sex, ActivityLevel activity, Goal goal) {
        EnumSet<InputError> errors = DailyGoalCalculator.validate(weightKg, heightCm, age);
        if (!errors.isEmpty()) {
            return errors;
        }
        if (sex == null || activity == null || goal == null) {
            message.setValue(new Event<>(new Message(R.string.err_profile_choices)));
            return errors;
        }
        DailyGoal result = DailyGoalCalculator.calculate(weightKg, heightCm, age, sex, activity, goal);
        dailyGoal.setValue(result);
        repository.saveProfile(weightKg, heightCm, age, sex.getCode(), activity.getCode(), goal.getCode(),
                result, new Callback<Void>() {
                    @Override
                    public void onSuccess(Void value) {
                        message.setValue(new Event<>(new Message(R.string.profile_saved)));
                    }

                    @Override
                    public void onError(AppError error) {
                        message.setValue(new Event<>(Message.of(error)));
                    }
                });
        return errors;
    }
}
