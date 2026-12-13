package si.fri.macrocounter.ui.entry;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.databinding.FragmentAddEntryBinding;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.domain.NutritionValues;
import si.fri.macrocounter.ui.common.SimpleTextWatcher;
import si.fri.macrocounter.ui.common.Ui;
import si.fri.macrocounter.ui.product.ProductFormFragment;

/** Zaslon »Dodaj zaužito«: vnos količine z živim predogledom in pot na »Uredi izdelek«. */
public class AddEntryFragment extends Fragment {

    public static final String ARG_BARCODE = "barcode";

    private FragmentAddEntryBinding binding;
    private AddEntryViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEntryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String barcode = requireArguments().getString(ARG_BARCODE);
        viewModel = new ViewModelProvider(this).get(AddEntryViewModel.class);

        binding.progress.setVisibility(View.VISIBLE);
        viewModel.getProduct().observe(getViewLifecycleOwner(), this::showProduct);
        viewModel.getPreview().observe(getViewLifecycleOwner(), this::showPreview);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getAdded().observe(getViewLifecycleOwner(), event -> {
            if (event.consume() != null) {
                NavHostFragment.findNavController(this).popBackStack(R.id.homeFragment, false);
            }
        });

        binding.quantityInput.addTextChangedListener(new SimpleTextWatcher(this::refreshPreview));
        binding.addButton.setOnClickListener(v -> {
            binding.quantityLayout.setError(null);
            if (!viewModel.add(Decimals.parseDouble(Ui.text(binding.quantityInput)))) {
                binding.quantityLayout.setError(getString(R.string.err_quantity_range,
                        Limits.QUANTITY_MIN, Limits.QUANTITY_MAX));
            }
        });
        binding.editProductButton.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString(ProductFormFragment.ARG_BARCODE, barcode);
            args.putBoolean(ProductFormFragment.ARG_EDIT, true);
            NavHostFragment.findNavController(this).navigate(R.id.action_addEntry_to_productForm, args);
        });

        viewModel.start(barcode);
    }

    private void refreshPreview() {
        viewModel.updatePreview(Decimals.parseDouble(Ui.text(binding.quantityInput)));
    }

    private void showProduct(Product p) {
        binding.progress.setVisibility(View.GONE);
        if (p == null) {
            return;
        }
        binding.productNameText.setText(p.getName());
        binding.per100Text.setText(getString(R.string.per100_values, p.getUnit(),
                Decimals.format1(p.getKcal100()), Decimals.format1(p.getProtein100()),
                Decimals.format1(p.getCarbs100()), Decimals.format1(p.getFat100())));
        binding.quantityLayout.setHint(getString(R.string.label_quantity, p.getUnit()));
        refreshPreview();
    }

    private void showPreview(NutritionValues values) {
        if (values == null) {
            binding.previewText.setText(getString(R.string.preview_values, "0", "0", "0", "0"));
            return;
        }
        binding.previewText.setText(getString(R.string.preview_values,
                Decimals.format1(values.getKcal()), Decimals.format1(values.getProtein()),
                Decimals.format1(values.getCarbs()), Decimals.format1(values.getFat())));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
