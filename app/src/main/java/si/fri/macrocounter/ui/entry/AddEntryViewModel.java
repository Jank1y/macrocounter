package si.fri.macrocounter.ui.entry;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.DiaryRepository;
import si.fri.macrocounter.data.ListenerHandle;
import si.fri.macrocounter.data.ProductRepository;
import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.domain.Dates;
import si.fri.macrocounter.domain.EntryCalculator;
import si.fri.macrocounter.domain.NutritionValues;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Zaslon »Dodaj zaužito« (US-03, US-05). */
public class AddEntryViewModel extends ViewModel {

    private final ProductRepository productRepository = new ProductRepository();
    private final DiaryRepository diaryRepository = new DiaryRepository();
    private final MutableLiveData<Product> product = new MutableLiveData<>();
    private final MutableLiveData<NutritionValues> preview = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> added = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private ListenerHandle productListener;

    public LiveData<Product> getProduct() {
        return product;
    }

    /** Živi predogled kalorij in makrohranil; {@code null}, če količina ni veljavna. */
    public LiveData<NutritionValues> getPreview() {
        return preview;
    }

    public LiveData<Event<Boolean>> getAdded() {
        return added;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    /** Posluša izdelek, da se po »Uredi izdelek« takoj uporabijo nove vrednosti. */
    public void start(String barcode) {
        if (productListener != null) {
            return;
        }
        productListener = productRepository.observe(barcode, new Callback<Product>() {
            @Override
            public void onSuccess(Product value) {
                product.setValue(value);
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    public void updatePreview(Double quantity) {
        Product p = product.getValue();
        if (p == null || quantity == null || !EntryCalculator.isQuantityValid(quantity)) {
            preview.setValue(null);
            return;
        }
        preview.setValue(EntryCalculator.calculate(p.getPer100(), quantity));
    }

    /** Doda vnos v dnevnik. Vrne {@code false}, če je količina izven območja (vnos se ne shrani). */
    public boolean add(Double quantity) {
        Product p = product.getValue();
        if (quantity == null || !EntryCalculator.isQuantityValid(quantity)) {
            return false;
        }
        if (p == null) {
            return true;
        }
        NutritionValues values = EntryCalculator.calculate(p.getPer100(), quantity);
        DiaryEntry entry = new DiaryEntry(null, Dates.today(), p.getBarcode(), p.getName(), quantity, values);
        diaryRepository.add(entry, new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                added.setValue(new Event<>(true));
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
        return true;
    }

    @Override
    protected void onCleared() {
        if (productListener != null) {
            productListener.remove();
        }
    }
}
