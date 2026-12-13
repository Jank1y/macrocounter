package si.fri.macrocounter.ui.merchant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.FragmentMerchantOrdersBinding;
import si.fri.macrocounter.domain.OrderStatus;
import si.fri.macrocounter.ui.common.OrderAdapter;
import si.fri.macrocounter.ui.common.OrderLabels;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Trgovec: Naročila«: filter po statusu in gumbi samo za dovoljene prehode. */
public class MerchantOrdersFragment extends Fragment {

    private FragmentMerchantOrdersBinding binding;
    private MerchantOrdersViewModel viewModel;
    private final Map<Integer, OrderStatus> chipStatus = new HashMap<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMerchantOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MerchantOrdersViewModel.class);
        OrderAdapter adapter = new OrderAdapter(true, (order, target) -> viewModel.changeStatus(order, target));
        binding.ordersList.setAdapter(adapter);

        buildFilterChips();

        viewModel.getVisibleOrders().observe(getViewLifecycleOwner(), orders -> {
            boolean loading = orders == null;
            binding.emptyText.setVisibility(!loading && orders.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(loading ? null : new ArrayList<>(orders));
            updateProgress();
        });
        viewModel.getBusy().observe(getViewLifecycleOwner(), b -> updateProgress());
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.start();
    }

    private void updateProgress() {
        boolean loading = viewModel.getVisibleOrders().getValue() == null;
        boolean busy = Boolean.TRUE.equals(viewModel.getBusy().getValue());
        binding.progress.setVisibility(loading || busy ? View.VISIBLE : View.GONE);
    }

    private void buildFilterChips() {
        chipStatus.clear();
        addChip(getString(R.string.filter_all), null);
        for (OrderStatus status : OrderStatus.values()) {
            addChip(getString(OrderLabels.status(status)), status);
        }
        binding.filterGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                viewModel.setFilter(chipStatus.get(checkedIds.get(0)));
            }
        });
        binding.filterGroup.check(binding.filterGroup.getChildAt(0).getId());
    }

    private void addChip(String text, @Nullable OrderStatus status) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_filter_chip, binding.filterGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(text);
        binding.filterGroup.addView(chip);
        chipStatus.put(chip.getId(), status);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
