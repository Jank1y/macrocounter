package si.fri.macrocounter.ui.myorders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.FragmentMyOrdersBinding;
import si.fri.macrocounter.ui.common.OrderAdapter;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Moja naročila« (US-11): seznam naročil s sprotnim statusom in preklicem novega naročila. */
public class MyOrdersFragment extends Fragment {

    private FragmentMyOrdersBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMyOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MyOrdersViewModel viewModel = new ViewModelProvider(this).get(MyOrdersViewModel.class);
        OrderAdapter adapter = new OrderAdapter(false, null);
        adapter.setCancelListener(order -> new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.order_cancel_confirm)
                .setNegativeButton(R.string.action_no, null)
                .setPositiveButton(R.string.action_yes, (d, w) -> viewModel.cancel(order))
                .show());
        binding.ordersList.setAdapter(adapter);

        viewModel.getOrders().observe(getViewLifecycleOwner(), orders -> {
            boolean loading = orders == null;
            binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.emptyText.setVisibility(!loading && orders.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(loading ? null : new ArrayList<>(orders));
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            binding.progress.setVisibility(View.GONE);
            Ui.snackbar(binding.getRoot(), event);
        });
        viewModel.start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
