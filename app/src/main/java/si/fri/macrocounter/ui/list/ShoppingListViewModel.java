package si.fri.macrocounter.ui.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.OrderRepository;
import si.fri.macrocounter.data.ProductRepository;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Seznam« (US-07). */
public class ShoppingListViewModel extends ViewModel {

    private final OrderRepository orderRepository = new OrderRepository();
    private final ProductRepository productRepository = new ProductRepository();
    private final MutableLiveData<List<ListItem>> items = new MutableLiveData<>();
    private final MutableLiveData<Event<List<Product>>> productsForPicker = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> noProducts = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private ListenerHandle listener;

    /** {@code null}, dokler se seznam nalaga. */
    public LiveData<List<ListItem>> getItems() {
        return items;
    }

    /** Uporabnikovi izdelki za izbiro v pogovornem oknu »Dodaj izdelek«. */
    public LiveData<Event<List<Product>>> getProductsForPicker() {
        return productsForPicker;
    }

    /** Baza izdelkov je prazna: »Najprej skenirajte kakšen izdelek« in gumb »Skeniraj«. */
    public LiveData<Event<Boolean>> getNoProducts() {
        return noProducts;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void start() {
        if (listener != null) {
            return;
        }
        listener = orderRepository.observeShoppingList(new Callback<List<ListItem>>() {
            @Override
            public void onSuccess(List<ListItem> value) {
                items.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    public void requestAddProduct() {
        productRepository.loadAll(new Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                if (products.isEmpty()) {
                    noProducts.setValue(new Event<>(true));
                } else {
                    productsForPicker.setValue(new Event<>(products));
                }
            }

            @Override
            public void onError(AppError error) {
                showError(error);
            }
        });
    }

    /**
     * Doda izdelek s številom kosov. Če je izdelek že na seznamu, se kosi seštejejo v eno postavko.
     * Vrne {@code false}, če bi bilo število kosov izven 1–99.
     */
    public boolean add(Product product, int pieces) {
        if (pieces < Limits.LIST_PIECES_MIN || pieces > Limits.LIST_PIECES_MAX) {
            return false;
        }
        int total = pieces;
        List<ListItem> current = items.getValue();
        if (current != null) {
            for (ListItem item : current) {
                if (item.getBarcode().equals(product.getBarcode())) {
                    total += item.getPieces();
                }
            }
        }
        if (total > Limits.LIST_PIECES_MAX) {
            return false;
        }
        orderRepository.setListItem(new ListItem(product.getBarcode(), product.getName(), total),
                new Callback<Void>() {
                    @Override
                    public void onSuccess(Void value) {
                        // Seznam se posodobi prek poslušalca.
                    }

                    @Override
                    public void onError(AppError error) {
                        showError(error);
                    }
                });
        return true;
    }

    public void remove(ListItem item) {
        orderRepository.removeListItem(item.getBarcode(), new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                // Postavka izgine prek poslušalca.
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

    /** Sporočilo o neveljavnem številu kosov. */
    public static Message piecesRangeMessage() {
        return new Message(R.string.err_pieces_range, Limits.LIST_PIECES_MIN, Limits.LIST_PIECES_MAX);
    }

    @Override
    protected void onCleared() {
        if (listener != null) {
            listener.remove();
        }
    }
}
