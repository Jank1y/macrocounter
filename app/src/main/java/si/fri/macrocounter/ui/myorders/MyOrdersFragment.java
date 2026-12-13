package si.fri.macrocounter.ui.myorders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;

import si.fri.macrocounter.databinding.FragmentMyOrdersBinding;
import si.fri.macrocounter.ui.common.OrderAdapter;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Moja naročila« (samo branje): seznam uporabnikovih naročil s statusom. */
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
        // Ob vsakem odprtju zaslona se naročila preberejo znova.
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
