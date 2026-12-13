package si.fri.macrocounter.ui.product;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.EnumSet;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ProductRepository;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.domain.ProductValidator;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Obrazec »Nov izdelek« in »Uredi izdelek« (US-03). */
public class ProductFormViewModel extends ViewModel {

    private final ProductRepository repository = new ProductRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Product>> loadedProduct = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> saved = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private boolean loadStarted;

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<Product>> getLoadedProduct() {
        return loadedProduct;
    }

    /** Črtna koda shranjenega izdelka. */
    public LiveData<Event<String>> getSaved() {
        return saved;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void loadForEdit(String barcode) {
        if (loadStarted) {
            return;
        }
        loadStarted = true;
        loading.setValue(true);
        repository.get(barcode, new Callback<Product>() {
            @Override
            public void onSuccess(Product product) {
                loading.setValue(false);
                if (product != null) {
                    loadedProduct.setValue(new Event<>(product));
                }
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    /** Preveri in shrani izdelek. Ob napakah se izdelek ne shrani. */
    public EnumSet<ProductValidator.Error> save(String barcode, String name, double kcal100,
                                                double protein100, double carbs100, double fat100,
                                                String unit) {
        EnumSet<ProductValidator.Error> errors =
                ProductValidator.validate(name, kcal100, protein100, carbs100, fat100);
        if (!errors.isEmpty()) {
            return errors;
        }
        Product product = new Product(barcode, name.trim(), kcal100, protein100, carbs100, fat100, unit);
        repository.save(product, new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                saved.setValue(new Event<>(barcode));
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
        return errors;
    }
}
