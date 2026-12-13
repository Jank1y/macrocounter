package si.fri.macrocounter.ui.order;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.OrderRepository;
import si.fri.macrocounter.data.ShopRepository;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.data.model.OrderLine;
import si.fri.macrocounter.data.model.Shop;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.ShoppingListMatcher;
import si.fri.macrocounter.domain.ShoppingListMatcher.MatchedLine;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;
import si.fri.macrocounter.util.NetworkMonitor;

/**
 * Zaslon »Naročilo« (US-08): izbira trgovca, ujemanje seznama s ponudbo (razdelek 8.6)
 * in oddaja v transakciji (razdelek 8.2).
 */
public class OrderViewModel extends AndroidViewModel {

    private final ShopRepository shopRepository = new ShopRepository();
    private final OrderRepository orderRepository = new OrderRepository();
    private final UserRepository userRepository = new UserRepository();

    private final MutableLiveData<List<Shop>> shops = new MutableLiveData<>();
    private final MutableLiveData<Shop> selectedShop = new MutableLiveData<>();
    private final MutableLiveData<ShoppingListMatcher.Result> match = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Boolean>> submitted = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    private List<ListItem> listItems;
    private List<Offer> offers;
    private String customerName;
    private boolean started;

    public OrderViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Shop>> getShops() {
        return shops;
    }

    public LiveData<Shop> getSelectedShop() {
        return selectedShop;
    }

    /** Rezultat ujemanja ali {@code null}, dokler trgovec ni izbran. */
    public LiveData<ShoppingListMatcher.Result> getMatch() {
        return match;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<Boolean>> getSubmitted() {
        return submitted;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void start() {
        if (started) {
            return;
        }
        started = true;
        loading.setValue(true);
        shopRepository.loadAllShops(new Callback<List<Shop>>() {
            @Override
            public void onSuccess(List<Shop> value) {
                loading.setValue(false);
                shops.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                showError(error);
            }
        });
        orderRepository.loadShoppingList(new Callback<List<ListItem>>() {
            @Override
            public void onSuccess(List<ListItem> value) {
                listItems = value;
                rematch();
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
        userRepository.loadProfile(new Callback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile value) {
                customerName = value.getName();
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    public void selectShop(int index) {
        List<Shop> list = shops.getValue();
        if (list == null || index < 0 || index >= list.size()) {
            return;
        }
        selectedShop.setValue(list.get(index));
        loadOffers();
    }

    private void loadOffers() {
        Shop shop = selectedShop.getValue();
        if (shop == null) {
            return;
        }
        offers = null;
        match.setValue(null);
        loading.setValue(true);
        shopRepository.loadActiveOffers(shop.getMerchantUid(), new Callback<List<Offer>>() {
            @Override
            public void onSuccess(List<Offer> value) {
                loading.setValue(false);
                offers = value;
                rematch();
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                showError(error);
            }
        });
    }

    private void rematch() {
        if (listItems == null || offers == null) {
            return;
        }
        List<ShoppingListMatcher.ListLine> lines = new ArrayList<>();
        for (ListItem item : listItems) {
            lines.add(new ShoppingListMatcher.ListLine(item.getBarcode(), item.getName(), item.getPieces()));
        }
        List<ShoppingListMatcher.OfferLine> offerLines = new ArrayList<>();
        for (Offer o : offers) {
            offerLines.add(new ShoppingListMatcher.OfferLine(o.getId(), o.getBarcode(), o.getName(),
                    o.getPriceCent(), o.getStock(), o.isActive()));
        }
        match.setValue(ShoppingListMatcher.match(lines, offerLines));
    }

    /**
     * Odda naročilo. Vrne {@code false}, če pri dostavi manjka naslov (»Vnesite naslov dostave«).
     */
    public boolean submit(DeliveryMethod method, String termDate, String address) {
        if (method == DeliveryMethod.DOSTAVA && address.isEmpty()) {
            return false;
        }
        if (!NetworkMonitor.get(getApplication()).isOnline()) {
            message.setValue(new Event<>(new Message(R.string.err_offline_order)));
            return true;
        }
        Shop shop = selectedShop.getValue();
        ShoppingListMatcher.Result result = match.getValue();
        if (shop == null || result == null || !result.hasOrderedLines()) {
            return true;
        }
        List<OrderLine> lines = new ArrayList<>();
        for (MatchedLine m : result.getOrderedLines()) {
            lines.add(new OrderLine(m.getOffer().getOfferId(), m.getOffer().getBarcode(), m.getOffer().getName(),
                    m.getOffer().getPriceCent(), m.getOrderedPieces()));
        }
        Order draft = new Order(null, orderRepository.currentUid(), shop.getMerchantUid(),
                customerName == null ? "" : customerName, shop.getName(), method.getCode(),
                method == DeliveryMethod.DOSTAVA ? address : null, termDate, null,
                lines, result.getTotalCent());
        loading.setValue(true);
        orderRepository.submitOrder(draft, new Callback<String>() {
            @Override
            public void onSuccess(String orderId) {
                loading.setValue(false);
                submitted.setValue(new Event<>(true));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                if (error == AppError.OFFER_CHANGED) {
                    // »Ponudba se je spremenila« in osvežena košarica.
                    message.setValue(new Event<>(new Message(R.string.err_offer_changed)));
                    loadOffers();
                } else if (error == AppError.NETWORK) {
                    message.setValue(new Event<>(new Message(R.string.err_offline_order)));
                } else {
                    showError(error);
                }
            }
        });
        return true;
    }

    private void showError(AppError error) {
        message.setValue(new Event<>(Message.of(error)));
    }
}
