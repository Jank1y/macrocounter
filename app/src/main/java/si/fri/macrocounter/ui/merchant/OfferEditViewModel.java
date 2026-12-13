package si.fri.macrocounter.ui.merchant;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.EnumSet;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.ShopRepository;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.domain.BarcodeValidator;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;

/** Obrazec za izdelek v ponudbi: dodajanje, cena, zaloga, deaktivacija (US-09). */
public class OfferEditViewModel extends ViewModel {

    public enum FieldError {
        BARCODE_INVALID,
        NAME_REQUIRED,
        PRICE_NUMBER,
        PRICE_NOT_POSITIVE,
        STOCK_NUMBER,
        STOCK_NEGATIVE
    }

    private final ShopRepository repository = new ShopRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Offer>> loadedOffer = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> duplicate = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> message = new MutableLiveData<>();
    private boolean loadStarted;

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Event<Offer>> getLoadedOffer() {
        return loadedOffer;
    }

    /** Črtna koda je že v ponudbi: »Izdelek s to črtno kodo je že v ponudbi«. */
    public LiveData<Event<Boolean>> getDuplicate() {
        return duplicate;
    }

    public LiveData<Event<Boolean>> getSaved() {
        return saved;
    }

    public LiveData<Event<Message>> getMessage() {
        return message;
    }

    public void load(String offerId) {
        if (loadStarted || offerId == null) {
            return;
        }
        loadStarted = true;
        loading.setValue(true);
        repository.loadOwnOffer(offerId, new Callback<Offer>() {
            @Override
            public void onSuccess(Offer offer) {
                loading.setValue(false);
                loadedOffer.setValue(new Event<>(offer));
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }

    /**
     * Preveri vnos in shrani. Pri novem izdelku najprej preveri, da črtne kode še ni v ponudbi.
     * Vrne napake polj; ob napaki se nič ne shrani.
     */
    public EnumSet<FieldError> save(String offerId, String barcode, String name,
                                    String priceText, String stockText, boolean active) {
        EnumSet<FieldError> errors = EnumSet.noneOf(FieldError.class);
        if (!BarcodeValidator.isValid(barcode)) {
            errors.add(FieldError.BARCODE_INVALID);
        }
        if (name.isEmpty()) {
            errors.add(FieldError.NAME_REQUIRED);
        }
        Integer priceCent = Money.parseCents(priceText);
        if (priceCent == null) {
            errors.add(FieldError.PRICE_NUMBER);
        } else if (priceCent <= Limits.OFFER_PRICE_MIN_EXCLUSIVE_CENT) {
            errors.add(FieldError.PRICE_NOT_POSITIVE);
        }
        Integer stock = Decimals.parseInt(stockText);
        if (stock == null) {
            errors.add(FieldError.STOCK_NUMBER);
        } else if (stock < Limits.OFFER_STOCK_MIN) {
            errors.add(FieldError.STOCK_NEGATIVE);
        }
        if (!errors.isEmpty()) {
            return errors;
        }
        Offer offer = new Offer(offerId, barcode, name, priceCent, stock, active);
        if (offerId != null) {
            write(offer);
            return errors;
        }
        loading.setValue(true);
        repository.isBarcodeInOwnOffer(barcode, new Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                loading.setValue(false);
                if (Boolean.TRUE.equals(exists)) {
                    duplicate.setValue(new Event<>(true));
                } else {
                    write(offer);
                }
            }

            @Override
            public void onError(AppError error) {
                loading.setValue(false);
                message.setValue(new Event<>(Message.of(error)));
            }
        });
        return errors;
    }

    private void write(Offer offer) {
        repository.saveOwnOffer(offer, new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                saved.setValue(new Event<>(true));
            }

            @Override
            public void onError(AppError error) {
                message.setValue(new Event<>(Message.of(error)));
            }
        });
    }
}
