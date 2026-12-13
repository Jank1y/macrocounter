package si.fri.macrocounter.ui.myorders;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.OrderRepository;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/**
 * Zaslon »Moja naročila« samo za branje: naročila se naložijo ob odprtju zaslona,
 * brez preklica in brez sprotnega osveževanja (to je US-11, izven obsega).
 */
public class MyOrdersViewModel extends ViewModel {

    private final OrderRepository repository = new OrderRepository();
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    /** {@code null}, dokler se naročila nalagajo. */
    public LiveData<List<Order>> getOrders() {
        return orders;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void load() {
        repository.loadMyOrders(new Callback<List<Order>>() {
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
}
