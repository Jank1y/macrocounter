package si.fri.macrocounter.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.Registration;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Prijava in registracija (US-01). */
public class AuthViewModel extends ViewModel {

    private final UserRepository repository = new UserRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> signedInRole = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    /** Vloga po uspešni prijavi ali registraciji. */
    public LiveData<Event<String>> getSignedInRole() {
        return signedInRole;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void login(String email, String password) {
        loading.setValue(true);
        repository.signIn(email, password, resultCallback());
    }

    public void register(Registration registration) {
        loading.setValue(true);
        repository.register(registration, resultCallback());
    }

    private Callback<String> resultCallback() {
        return new Callback<String>() {
            @Override
            public void onSuccess(String role) {
                loading.setValue(false);
                signedInRole.setValue(new Event<>(role));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        };
    }
}
