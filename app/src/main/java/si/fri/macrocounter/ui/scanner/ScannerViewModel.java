package si.fri.macrocounter.ui.scanner;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ProductRepository;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Iskanje prebrane črtne kode v uporabnikovi bazi izdelkov (US-03, razdelek 8.1). */
public class ScannerViewModel extends ViewModel {

    /** Rezultat iskanja: ali je izdelek že v bazi. */
    public static final class LookupResult {
        public final String barcode;
        public final boolean known;

        LookupResult(String barcode, boolean known) {
            this.barcode = barcode;
            this.known = known;
        }
    }

    private final ProductRepository repository = new ProductRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<LookupResult>> result = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<LookupResult>> getResult() {
        return result;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void lookup(String barcode) {
        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }
        loading.setValue(true);
        repository.get(barcode, new Callback<Product>() {
            @Override
            public void onSuccess(Product product) {
                loading.setValue(false);
                result.setValue(new Event<>(new LookupResult(barcode, product != null)));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }
}
