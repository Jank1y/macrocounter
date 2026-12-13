package si.fri.macrocounter.ui.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.textfield.TextInputLayout;

import java.util.EnumSet;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.databinding.FragmentProductFormBinding;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.domain.ProductValidator;
import si.fri.macrocounter.ui.common.Ui;
import si.fri.macrocounter.ui.entry.AddEntryFragment;

/**
 * Obrazec »Nov izdelek« (ob prvem skeniranju) ali »Uredi izdelek« (iz »Dodaj zaužito«).
 * Hranilne vrednosti so na 100 g ali 100 ml.
 */
public class ProductFormFragment extends Fragment {

    public static final String ARG_BARCODE = "barcode";
    public static final String ARG_EDIT = "edit";

    private FragmentProductFormBinding binding;
    private ProductFormViewModel viewModel;
    private String barcode;
    private boolean editMode;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProductFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = requireArguments();
        barcode = args.getString(ARG_BARCODE);
        editMode = args.getBoolean(ARG_EDIT, false);
        viewModel = new ViewModelProvider(this).get(ProductFormViewModel.class);

        if (editMode) {
            requireActivity().setTitle(R.string.action_edit_product);
        }
        binding.barcodeText.setText(barcode);

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getLoadedProduct().observe(getViewLifecycleOwner(), event -> {
            Product p = event.consume();
            if (p != null) {
                fill(p);
            }
        });
        viewModel.getSaved().observe(getViewLifecycleOwner(), event -> {
            String savedBarcode = event.consume();
            if (savedBarcode == null) {
                return;
            }
            NavController nav = NavHostFragment.findNavController(this);
            if (editMode) {
                nav.popBackStack();
            } else {
                Bundle next = new Bundle();
                next.putString(AddEntryFragment.ARG_BARCODE, savedBarcode);
                nav.navigate(R.id.action_productForm_to_addEntry, next);
            }
        });

        binding.saveButton.setOnClickListener(v -> save());
        if (editMode) {
            viewModel.loadForEdit(barcode);
        }
    }

    private void fill(Product p) {
        binding.nameInput.setText(p.getName());
        binding.kcalInput.setText(Decimals.format1(p.getKcal100()));
        binding.proteinInput.setText(Decimals.format1(p.getProtein100()));
        binding.carbsInput.setText(Decimals.format1(p.getCarbs100()));
        binding.fatInput.setText(Decimals.format1(p.getFat100()));
        binding.unitGroup.check(Product.UNIT_ML.equals(p.getUnit()) ? R.id.unit_ml : R.id.unit_g);
    }

    private Double readNumber(TextInputLayout layout) {
        Double value = Decimals.parseDouble(Ui.text(layout));
        if (value == null) {
            layout.setError(getString(R.string.err_number));
        }
        return value;
    }

    private void save() {
        Ui.clearErrors(binding.nameLayout, binding.kcalLayout, binding.proteinLayout,
                binding.carbsLayout, binding.fatLayout);
        String name = Ui.text(binding.nameInput);
        Double kcal = readNumber(binding.kcalLayout);
        Double protein = readNumber(binding.proteinLayout);
        Double carbs = readNumber(binding.carbsLayout);
        Double fat = readNumber(binding.fatLayout);
        if (kcal == null || protein == null || carbs == null || fat == null) {
            return;
        }
        String unit = binding.unitGroup.getCheckedButtonId() == R.id.unit_ml ? Product.UNIT_ML : Product.UNIT_G;
        EnumSet<ProductValidator.Error> errors =
                viewModel.save(barcode, name, kcal, protein, carbs, fat, unit);
        if (errors.contains(ProductValidator.Error.NAME_LENGTH)) {
            binding.nameLayout.setError(getString(R.string.err_name_length, Limits.PRODUCT_NAME_MAX));
        }
        if (errors.contains(ProductValidator.Error.KCAL_RANGE)) {
            binding.kcalLayout.setError(getString(R.string.err_kcal_range, Limits.KCAL100_MIN, Limits.KCAL100_MAX));
        }
        if (errors.contains(ProductValidator.Error.MACRO_NEGATIVE)) {
            String text = getString(R.string.err_negative);
            if (protein < 0) {
                binding.proteinLayout.setError(text);
            }
            if (carbs < 0) {
                binding.carbsLayout.setError(text);
            }
            if (fat < 0) {
                binding.fatLayout.setError(text);
            }
        }
        if (errors.contains(ProductValidator.Error.MACRO_SUM)) {
            binding.fatLayout.setError(getString(R.string.err_macro_sum));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
