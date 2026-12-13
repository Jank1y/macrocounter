package si.fri.macrocounter.ui.merchant;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.OrderRepository;
import si.fri.macrocounter.data.model.ConfirmOutcome;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.OrderStatus;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Trgovec: Naročila«: prejeta naročila s filtrom po statusu in prehodi statusa (US-10). */
public class MerchantOrdersViewModel extends ViewModel {

    private final OrderRepository repository = new OrderRepository();
    private final MutableLiveData<List<Order>> allOrders = new MutableLiveData<>();
    private final MutableLiveData<OrderStatus> filter = new MutableLiveData<>(null);
    private final MediatorLiveData<List<Order>> visibleOrders = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private ListenerHandle listener;

    public MerchantOrdersViewModel() {
        visibleOrders.addSource(allOrders, list -> applyFilter());
        visibleOrders.addSource(filter, status -> applyFilter());
    }

    /** {@code null}, dokler se naročila nalagajo. */
    public LiveData<List<Order>> getVisibleOrders() {
        return visibleOrders;
    }

    public LiveData<Boolean> getBusy() {
        return busy;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** {@code null} pomeni vsa naročila. */
    public void setFilter(OrderStatus status) {
        filter.setValue(status);
    }

    public void start() {
        if (listener != null) {
            return;
        }
        listener = repository.observeMerchantOrders(new Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> value) {
                allOrders.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    private void applyFilter() {
        List<Order> all = allOrders.getValue();
        if (all == null) {
            visibleOrders.setValue(null);
            return;
        }
        OrderStatus status = filter.getValue();
        List<Order> result = new ArrayList<>();
        for (Order o : all) {
            if (status == null || status.getCode().equals(o.getStatus())) {
                result.add(o);
            }
        }
        visibleOrders.setValue(result);
    }

    /** Izvede prehod, če je dovoljen. »Potrdi« teče v transakciji z zmanjšanjem zaloge. */
    public void changeStatus(Order order, OrderStatus target) {
        OrderStatus current = OrderStatus.fromCode(order.getStatus());
        DeliveryMethod method = DeliveryMethod.fromCode(order.getMethod());
        if (current == null || !current.canMerchantChangeTo(target, method)) {
            return;
        }
        if (target == OrderStatus.POTRJENO) {
            confirm(order);
            return;
        }
        repository.updateStatus(order.getId(), target, new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                // Kartica se posodobi prek poslušalca naročil.
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    private void confirm(Order order) {
        busy.setValue(true);
        repository.confirmOrder(order.getId(), new Callback<ConfirmOutcome>() {
            @Override
            public void onSuccess(ConfirmOutcome outcome) {
                busy.setValue(false);
                if (outcome.getType() == ConfirmOutcome.Type.INSUFFICIENT_STOCK) {
                    message.setValue(new Event<>(new Message(R.string.err_stock_insufficient,
                            outcome.getProductName(), outcome.getAvailable(), outcome.getRequested())));
                }
            }

            @Override
            public void onError(AppError error) {
                busy.setValue(false);
                // Razdelek 7.2: transakcija brez povezave se ne izvede.
                message.setValue(new Event<>(error == AppError.NETWORK
                        ? new Message(R.string.err_offline_order)
                        : Message.of(error)));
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
