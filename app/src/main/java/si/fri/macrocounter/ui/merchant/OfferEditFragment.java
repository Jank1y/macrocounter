package si.fri.macrocounter.ui.merchant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import java.util.EnumSet;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.databinding.FragmentOfferEditBinding;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.ui.common.Ui;
import si.fri.macrocounter.ui.merchant.OfferEditViewModel.FieldError;
import si.fri.macrocounter.ui.scanner.ScannerFragment;

/**
 * Obrazec za izdelek v ponudbi. Črtno kodo trgovec skenira (ikona v polju) ali vnese ročno.
 */
public class OfferEditFragment extends Fragment {

    public static final String ARG_OFFER_ID = "offerId";

    private FragmentOfferEditBinding binding;
    private OfferEditViewModel viewModel;
    private String offerId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOfferEditBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        offerId = getArguments() == null ? null : getArguments().getString(ARG_OFFER_ID);
        viewModel = new ViewModelProvider(this).get(OfferEditViewModel.class);
        NavController nav = NavHostFragment.findNavController(this);

        boolean editing = offerId != null;
        binding.barcodeInput.setEnabled(!editing);
        binding.barcodeLayout.setEndIconVisible(!editing);
        binding.barcodeLayout.setEndIconOnClickListener(v -> nav.navigate(R.id.action_offerEdit_to_scanner));

        // Koda, ki jo vrne skener.
        NavBackStackEntry entry = nav.getCurrentBackStackEntry();
        if (entry != null) {
            SavedStateHandle handle = entry.getSavedStateHandle();
            handle.<String>getLiveData(ScannerFragment.RESULT_BARCODE).observe(getViewLifecycleOwner(), code -> {
                if (code != null) {
                    binding.barcodeInput.setText(code);
                    handle.remove(ScannerFragment.RESULT_BARCODE);
                }
            });
        }

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            binding.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
            binding.saveButton.setEnabled(!busy);
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getLoadedOffer().observe(getViewLifecycleOwner(), event -> {
            Offer offer = event.consume();
            if (offer != null) {
                binding.barcodeInput.setText(offer.getBarcode());
                binding.nameInput.setText(offer.getName());
                binding.priceInput.setText(Money.toEuroInput(offer.getPriceCent()));
                binding.stockInput.setText(String.valueOf(offer.getStock()));
                binding.activeSwitch.setChecked(offer.isActive());
            }
        });
        viewModel.getDuplicate().observe(getViewLifecycleOwner(), event -> {
            if (event.consume() != null) {
                binding.barcodeLayout.setError(getString(R.string.err_duplicate_barcode));
            }
        });
        viewModel.getSaved().observe(getViewLifecycleOwner(), event -> {
            if (event.consume() != null) {
                nav.popBackStack();
            }
        });

        binding.saveButton.setOnClickListener(v -> save());
        viewModel.load(offerId);
    }

    private void save() {
        Ui.clearErrors(binding.barcodeLayout, binding.nameLayout, binding.priceLayout, binding.stockLayout);
        EnumSet<FieldError> errors = viewModel.save(offerId,
                Ui.text(binding.barcodeInput),
                Ui.text(binding.nameInput),
                Ui.text(binding.priceInput),
                Ui.text(binding.stockInput),
                binding.activeSwitch.isChecked());
        if (errors.contains(FieldError.BARCODE_INVALID)) {
            binding.barcodeLayout.setError(getString(R.string.err_barcode_invalid));
        }
        if (errors.contains(FieldError.NAME_REQUIRED)) {
            binding.nameLayout.setError(getString(R.string.err_required));
        }
        if (errors.contains(FieldError.PRICE_NUMBER)) {
            binding.priceLayout.setError(getString(R.string.err_number));
        } else if (errors.contains(FieldError.PRICE_NOT_POSITIVE)) {
            binding.priceLayout.setError(getString(R.string.err_price_positive));
        }
        if (errors.contains(FieldError.STOCK_NUMBER)) {
            binding.stockLayout.setError(getString(R.string.err_number));
        } else if (errors.contains(FieldError.STOCK_NEGATIVE)) {
            binding.stockLayout.setError(getString(R.string.err_stock_negative));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
