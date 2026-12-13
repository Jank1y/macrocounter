package si.fri.macrocounter.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.DiaryRepository;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.ProductRepository;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.Dates;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Domov«: dnevni cilj, današnji vnosi in izbris vnosa (US-05). */
public class HomeViewModel extends ViewModel {

    private final UserRepository userRepository = new UserRepository();
    private final DiaryRepository diaryRepository = new DiaryRepository();
    private final ProductRepository productRepository = new ProductRepository();

    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<List<DiaryEntry>> entries = new MutableLiveData<>();
    private final MutableLiveData<Map<String, String>> units = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    private ListenerHandle profileListener;
    private ListenerHandle entriesListener;
    private String currentDate;

    public LiveData<UserProfile> getProfile() {
        return profile;
    }

    /** {@code null}, dokler se vnosi nalagajo. */
    public LiveData<List<DiaryEntry>> getEntries() {
        return entries;
    }

    public LiveData<Map<String, String>> getUnits() {
        return units;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** Začne poslušati profil in današnje vnose; ob spremembi datuma preklopi na nov dan. */
    public void start() {
        if (profileListener == null) {
            profileListener = userRepository.observeProfile(new Callback<UserProfile>() {
                @Override
                public void onSuccess(UserProfile value) {
                    profile.setValue(value);
                }

                @Override
                public void onError(AppError error) {
                    showError(error);
                }
            });
        }
        String today = Dates.today();
        if (!today.equals(currentDate)) {
            currentDate = today;
            if (entriesListener != null) {
                entriesListener.remove();
            }
            entries.setValue(null);
            entriesListener = diaryRepository.observeDay(today, new Callback<List<DiaryEntry>>() {
                @Override
                public void onSuccess(List<DiaryEntry> value) {
                    entries.setValue(value);
                }

                @Override
                public void onError(AppError error) {
                    showError(error);
                }
            });
        }
        loadUnits();
    }

    private void loadUnits() {
        productRepository.loadAll(new Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                Map<String, String> map = new HashMap<>();
                for (Product p : products) {
                    map.put(p.getBarcode(), p.getUnit());
                }
                units.setValue(map);
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    public void delete(DiaryEntry entry) {
        diaryRepository.delete(entry.getId(), new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                // Seznam in seštevek se posodobita prek poslušalca vnosov.
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    private void showError(AppError error) {
        message.setValue(new Event<>(Message.of(error)));
    }

    @Override
    protected void onCleared() {
        if (profileListener != null) {
            profileListener.remove();
        }
        if (entriesListener != null) {
            entriesListener.remove();
        }
    }
}
