package si.fri.macrocounter.ui.merchant;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.ShopRepository;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Trgovec: Ponudba« (US-09). */
public class OfferViewModel extends ViewModel {

    private final ShopRepository repository = new ShopRepository();
    private final MutableLiveData<List<Offer>> offers = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private ListenerHandle listener;

    /** {@code null}, dokler se ponudba nalaga. */
    public LiveData<List<Offer>> getOffers() {
        return offers;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void start() {
        if (listener != null) {
            return;
        }
        listener = repository.observeOwnOffers(new Callback<List<Offer>>() {
            @Override
            public void onSuccess(List<Offer> value) {
                offers.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    @Override
    protected void onCleared() {
        if (listener != null) {
            listener.remove();
        }
    }
}
