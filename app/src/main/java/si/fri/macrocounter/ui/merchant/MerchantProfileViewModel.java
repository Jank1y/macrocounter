package si.fri.macrocounter.ui.merchant;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ShopRepository;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.Shop;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Profil trgovca: podatki računa in trgovine. */
public class MerchantProfileViewModel extends ViewModel {

    private final UserRepository userRepository = new UserRepository();
    private final ShopRepository shopRepository = new ShopRepository();
    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<Shop> shop = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private boolean loadStarted;

    public LiveData<UserProfile> getProfile() {
        return profile;
    }

    public LiveData<Shop> getShop() {
        return shop;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void load() {
        if (loadStarted) {
            return;
        }
        loadStarted = true;
        loading.setValue(true);
        userRepository.loadProfile(new Callback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile value) {
                profile.setValue(value);
                shopRepository.loadShop(value.getUid(), new Callback<Shop>() {
                    @Override
                    public void onSuccess(Shop s) {
                        loading.setValue(false);
                        shop.setValue(s);
                    }

                    @Override
                    public void onError(AppError error) {
                        showError(error);
                    }
                });
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    private void showError(AppError error) {
        loading.setValue(false);
        message.setValue(new Event<>(Message.of(error)));
    }
}
