package si.fri.macrocounter.ui.subscription;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.SubscriptionRepository;
import si.fri.macrocounter.domain.PaymentSimulator;
import si.fri.macrocounter.domain.Subscription;
import si.fri.macrocounter.domain.SubscriptionPlan;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Naročnina Premium s simuliranim plačilom (US-12). */
public class SubscriptionViewModel extends ViewModel {

    private final SubscriptionRepository repository = new SubscriptionRepository();
    private final MutableLiveData<Subscription> subscription = new MutableLiveData<>();
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> cardError = new MutableLiveData<>();

    /** {@code null}, dokler se stanje nalaga. */
    public LiveData<Subscription> getSubscription() {
        return subscription;
    }

    public LiveData<Boolean> getBusy() {
        return busy;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** Napaka številke kartice, prikazana ob polju. */
    public LiveData<Event<Message>> getCardError() {
        return cardError;
    }

    public void load() {
        busy.setValue(true);
        repository.load(new Callback<Subscription>() {
            @Override
            public void onSuccess(Subscription value) {
                busy.setValue(false);
                subscription.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                busy.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    public void pay(SubscriptionPlan plan, String cardNumber) {
        PaymentSimulator.Result result = PaymentSimulator.charge(cardNumber);
        if (result == PaymentSimulator.Result.INVALID) {
            cardError.setValue(new Event<>(new Message(R.string.err_card_invalid)));
            return;
        }
        if (result == PaymentSimulator.Result.DECLINED) {
            message.setValue(new Event<>(new Message(R.string.err_payment_declined)));
            return;
        }
        busy.setValue(true);
        repository.activate(plan, new Callback<Subscription>() {
            @Override
            public void onSuccess(Subscription value) {
                busy.setValue(false);
                subscription.setValue(value);
                message.setValue(new Event<>(new Message(R.string.sub_activated)));
            }

            @Override
            public void onError(AppError error) {
                busy.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    public void cancel() {
        busy.setValue(true);
        repository.cancel(new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                busy.setValue(false);
                subscription.setValue(Subscription.FREE);
                message.setValue(new Event<>(new Message(R.string.sub_cancelled)));
            }

            @Override
            public void onError(AppError error) {
                busy.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }
}
