package si.fri.macrocounter.ui.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Shop;
import si.fri.macrocounter.databinding.FragmentOrderBinding;
import si.fri.macrocounter.domain.Dates;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.domain.ShoppingListMatcher;
import si.fri.macrocounter.ui.common.Ui;

/**
 * Zaslon »Naročilo«: izbira trgovca, postavke iz njegove ponudbe, način, termin, naslov dostave
 * in skupna cena. Po oddaji se odpre »Moja naročila«.
 */
public class OrderFragment extends Fragment {

    private static final String STATE_DATE = "termDate";

    private FragmentOrderBinding binding;
    private OrderViewModel viewModel;
    private String termDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        OrderLineAdapter adapter = new OrderLineAdapter();
        binding.linesList.setAdapter(adapter);

        termDate = savedInstanceState == null ? Dates.today() : savedInstanceState.getString(STATE_DATE, Dates.today());
        binding.dateInput.setText(termDate);
        binding.dateInput.setOnClickListener(v -> pickDate());

        binding.methodGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> updateAddressVisibility());
        binding.shopInput.setOnItemClickListener((parent, v, position, id) -> viewModel.selectShop(position));
        binding.submitButton.setOnClickListener(v -> submit());

        viewModel.getShops().observe(getViewLifecycleOwner(), shops -> {
            List<String> names = new ArrayList<>();
            for (Shop s : shops) {
                names.add(s.getName());
            }
            binding.shopInput.setAdapter(new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_list_item_1, names));
            binding.noShopsText.setVisibility(shops.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getSelectedShop().observe(getViewLifecycleOwner(), this::applyShopMethods);
        viewModel.getMatch().observe(getViewLifecycleOwner(), result -> {
            adapter.submitList(result == null ? null : new ArrayList<>(result.getLines()));
            renderMatch(result);
        });
        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE);
            renderMatch(viewModel.getMatch().getValue());
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getSubmitted().observe(getViewLifecycleOwner(), event -> {
            if (event.consume() != null) {
                NavHostFragment.findNavController(this).navigate(R.id.action_order_to_myOrders);
            }
        });
        viewModel.start();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE, termDate);
    }

    private void renderMatch(@Nullable ShoppingListMatcher.Result result) {
        boolean loading = Boolean.TRUE.equals(viewModel.getLoading().getValue());
        if (result == null) {
            binding.noMatchText.setVisibility(View.GONE);
            binding.totalText.setText(null);
            binding.submitButton.setEnabled(false);
            return;
        }
        boolean orderable = result.hasOrderedLines();
        binding.noMatchText.setVisibility(orderable ? View.GONE : View.VISIBLE);
        binding.totalText.setText(getString(R.string.order_total, Money.format(result.getTotalCent())));
        binding.submitButton.setEnabled(orderable && !loading);
    }

    /** Ponudi samo načine, ki jih trgovec podpira. */
    private void applyShopMethods(@Nullable Shop shop) {
        if (shop == null) {
            return;
        }
        binding.methodPickup.setEnabled(shop.isPickup());
        binding.methodDelivery.setEnabled(shop.isDelivery());
        int checked = binding.methodGroup.getCheckedButtonId();
        boolean validChoice = (checked == R.id.method_pickup && shop.isPickup())
                || (checked == R.id.method_delivery && shop.isDelivery());
        if (!validChoice) {
            binding.methodGroup.check(shop.isPickup() ? R.id.method_pickup : R.id.method_delivery);
        }
        updateAddressVisibility();
    }

    private DeliveryMethod selectedMethod() {
        return binding.methodGroup.getCheckedButtonId() == R.id.method_delivery
                ? DeliveryMethod.DOSTAVA : DeliveryMethod.PREVZEM;
    }

    private void updateAddressVisibility() {
        boolean delivery = selectedMethod() == DeliveryMethod.DOSTAVA;
        binding.addressLayout.setVisibility(delivery ? View.VISIBLE : View.GONE);
        if (!delivery) {
            binding.addressLayout.setError(null);
        }
    }

    private void pickDate() {
        long todayUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long selectedUtc = LocalDate.parse(termDate, Dates.FORMAT).atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli();
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setStart(todayUtc)
                .setValidator(DateValidatorPointForward.from(todayUtc))
                .build();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.label_date)
                .setSelection(selectedUtc)
                .setCalendarConstraints(constraints)
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            termDate = Dates.format(Instant.ofEpochMilli(selection).atZone(ZoneOffset.UTC).toLocalDate());
            if (binding != null) {
                binding.dateInput.setText(termDate);
            }
        });
        picker.show(getChildFragmentManager(), "termDate");
    }

    private void submit() {
        binding.addressLayout.setError(null);
        DeliveryMethod method = selectedMethod();
        if (!viewModel.submit(method, termDate, Ui.text(binding.addressInput))) {
            binding.addressLayout.setError(getString(R.string.err_address_required));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
