package si.fri.macrocounter.ui.myorders;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.OrderRepository;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Moja naročila« (US-11): sprotno osveževanje statusa in preklic naročila v statusu »novo«. */
public class MyOrdersViewModel extends ViewModel {

    private final OrderRepository repository = new OrderRepository();
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private ListenerHandle listener;

    /** {@code null}, dokler se naročila nalagajo. */
    public LiveData<List<Order>> getOrders() {
        return orders;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** Začne poslušati naročila; ponovni klic ne ustvari novega poslušalca. */
    public void start() {
        if (listener != null) {
            return;
        }
        listener = repository.observeMyOrders(new Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> value) {
                orders.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    public void cancel(Order order) {
        repository.cancelOrder(order.getId(), new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                // Nov status pride prek poslušalca.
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
            listener = null;
        }
    }
}
