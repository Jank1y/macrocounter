package si.fri.macrocounter.ui.list;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.databinding.DialogPiecesBinding;
import si.fri.macrocounter.databinding.FragmentShoppingListBinding;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.ui.common.Ui;

/**
 * Zaslon »Seznam« (US-07): dodajanje izdelkov iz uporabnikove baze, združevanje enakih izdelkov,
 * podrs za odstranitev in pot na zaslon »Naročilo«.
 */
public class ShoppingListFragment extends Fragment {

    private FragmentShoppingListBinding binding;
    private ShoppingListViewModel viewModel;
    private ListItemAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShoppingListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ShoppingListViewModel.class);
        adapter = new ListItemAdapter();
        binding.itemsList.setAdapter(adapter);
        attachSwipeToRemove(binding.itemsList);

        binding.addButton.setOnClickListener(v -> viewModel.requestAddProduct());
        binding.orderButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_list_to_order));

        viewModel.getItems().observe(getViewLifecycleOwner(), items -> {
            boolean loading = items == null;
            binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.emptyText.setVisibility(!loading && items.isEmpty() ? View.VISIBLE : View.GONE);
            binding.orderButton.setEnabled(!loading && !items.isEmpty());
            adapter.submitList(loading ? null : new ArrayList<>(items));
        });
        viewModel.getProductsForPicker().observe(getViewLifecycleOwner(), event -> {
            List<Product> products = event.consume();
            if (products != null) {
                showProductPicker(products);
            }
        });
        viewModel.getNoProducts().observe(getViewLifecycleOwner(), event -> {
            if (event.consume() != null) {
                showScanFirst();
            }
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.start();
    }

    /** »Najprej skenirajte kakšen izdelek« z gumbom »Skeniraj«. */
    private void showScanFirst() {
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.first_scan)
                .setPositiveButton(R.string.action_scan, (d, w) ->
                        NavHostFragment.findNavController(this).navigate(R.id.action_list_to_scanner))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showProductPicker(List<Product> products) {
        String[] names = new String[products.size()];
        for (int i = 0; i < products.size(); i++) {
            names[i] = products.get(i).getName();
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.choose_product)
                .setItems(names, (d, which) -> showPiecesDialog(products.get(which)))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showPiecesDialog(Product product) {
        DialogPiecesBinding dialogBinding = DialogPiecesBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(product.getName())
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.action_confirm, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            Integer pieces = Decimals.parseInt(Ui.text(dialogBinding.piecesInput));
            if (pieces != null && viewModel.add(product, pieces)) {
                dialog.dismiss();
            } else {
                dialogBinding.piecesLayout.setError(
                        ShoppingListViewModel.piecesRangeMessage().resolve(requireContext()));
            }
        }));
        dialog.show();
    }

    private void attachSwipeToRemove(RecyclerView list) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    ListItem item = adapter.getListItem(position);
                    viewModel.remove(item);
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(list);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
