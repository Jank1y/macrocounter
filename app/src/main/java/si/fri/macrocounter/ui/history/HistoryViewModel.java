package si.fri.macrocounter.ui.history;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.DiaryRepository;
import si.fri.macrocounter.data.SubscriptionRepository;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.DayTotals;
import si.fri.macrocounter.domain.HistoryAggregator;
import si.fri.macrocounter.domain.NutritionValues;
import si.fri.macrocounter.domain.Subscription;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zgodovina in napredek (US-06): 7 dni v brezplačni različici, 30 dni z grafom v različici Premium. */
public class HistoryViewModel extends ViewModel {

    public static final int FREE_DAYS = 7;
    public static final int PREMIUM_DAYS = 30;

    /** Naložen prikaz: stanje naročnine, dnevni cilj in dnevi (najnovejši prvi). */
    public static final class State {
        public final boolean premium;
        public final Integer goalKcal;
        public final List<DayTotals> days;

        State(boolean premium, Integer goalKcal, List<DayTotals> days) {
            this.premium = premium;
            this.goalKcal = goalKcal;
            this.days = days;
        }
    }

    private final SubscriptionRepository subscriptionRepository = new SubscriptionRepository();
    private final UserRepository userRepository = new UserRepository();
    private final DiaryRepository diaryRepository = new DiaryRepository();

    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    /** {@code null}, dokler se zgodovina nalaga. */
    public LiveData<State> getState() {
        return state;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void load() {
        state.setValue(null);
        subscriptionRepository.load(new Callback<Subscription>() {
            @Override
            public void onSuccess(Subscription subscription) {
                loadGoal(subscription.isPremium());
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    private void loadGoal(boolean premium) {
        userRepository.loadProfile(new Callback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                loadEntries(premium, profile.getGoalKcal());
            }

            @Override
            public void onError(AppError error) {
                // Brez profila ni cilja, zgodovina se vseeno prikaže.
                loadEntries(premium, null);
            }
        });
    }

    private void loadEntries(boolean premium, Integer goalKcal) {
        int days = premium ? PREMIUM_DAYS : FREE_DAYS;
        LocalDate today = LocalDate.now();
        String from = si.fri.macrocounter.domain.Dates.format(today.minusDays(days - 1L));
        diaryRepository.loadSince(from, new Callback<List<DiaryEntry>>() {
            @Override
            public void onSuccess(List<DiaryEntry> entries) {
                List<String> dates = new ArrayList<>();
                List<NutritionValues> values = new ArrayList<>();
                for (DiaryEntry e : entries) {
                    dates.add(e.getDate());
                    values.add(e.getValues());
                }
                state.setValue(new State(premium, goalKcal,
                        HistoryAggregator.lastDays(dates, values, today, days)));
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }
}
