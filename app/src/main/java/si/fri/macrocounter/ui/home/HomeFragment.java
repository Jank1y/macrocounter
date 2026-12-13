package si.fri.macrocounter.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.databinding.FragmentHomeBinding;
import si.fri.macrocounter.domain.DailySummary;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.NutritionValues;
import si.fri.macrocounter.ui.common.Ui;

/**
 * Zaslon »Domov«: preostale kalorije ali »Presežek: n kcal«, poraba makrohranil glede na cilj
 * in seznam današnjih vnosov. Podrs vnosa v stran in potrditev ga izbriše (US-05).
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private EntryAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        adapter = new EntryAdapter();
        binding.entriesList.setAdapter(adapter);
        attachSwipeToDelete(binding.entriesList);

        binding.scanFab.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_home_to_scanner));

        viewModel.getProfile().observe(getViewLifecycleOwner(), p -> render());
        viewModel.getEntries().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list == null ? null : new ArrayList<>(list));
            render();
        });
        viewModel.getUnits().observe(getViewLifecycleOwner(), adapter::setUnits);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
    }

    @Override
    public void onStart() {
        super.onStart();
        viewModel.start();
    }

    private void render() {
        List<DiaryEntry> entries = viewModel.getEntries().getValue();
        UserProfile profile = viewModel.getProfile().getValue();

        boolean loading = entries == null;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.emptyText.setVisibility(!loading && entries.isEmpty() ? View.VISIBLE : View.GONE);

        List<NutritionValues> values = new ArrayList<>();
        if (entries != null) {
            for (DiaryEntry e : entries) {
                values.add(e.getValues());
            }
        }
        Integer goalKcal = profile == null ? null : profile.getGoalKcal();
        DailySummary summary = DailySummary.of(goalKcal, values);
        NutritionValues totals = summary.getTotals();

        if (summary.hasGoal()) {
            binding.goalNotSetText.setVisibility(View.GONE);
            binding.remainingText.setVisibility(View.VISIBLE);
            binding.remainingText.setText(summary.isOverGoal()
                    ? getString(R.string.surplus_kcal, summary.getSurplusKcal())
                    : getString(R.string.remaining_kcal, summary.getRemainingKcal()));
            binding.consumedText.setText(getString(R.string.consumed_of_goal,
                    summary.getConsumedKcal(), goalKcal));
        } else {
            binding.goalNotSetText.setVisibility(profile == null ? View.GONE : View.VISIBLE);
            binding.remainingText.setVisibility(View.GONE);
            binding.consumedText.setText(getString(R.string.consumed_kcal, summary.getConsumedKcal()));
        }

        bindMacro(binding.proteinValue, binding.proteinProgress, totals.getProtein(),
                profile == null ? null : profile.getGoalProtein());
        bindMacro(binding.carbsValue, binding.carbsProgress, totals.getCarbs(),
                profile == null ? null : profile.getGoalCarbs());
        bindMacro(binding.fatValue, binding.fatProgress, totals.getFat(),
                profile == null ? null : profile.getGoalFat());
    }

    private void bindMacro(TextView valueView, LinearProgressIndicator progress, double consumed, Integer goal) {
        if (goal == null || goal <= 0) {
            valueView.setText(getString(R.string.macro_amount, Decimals.format1(consumed)));
            progress.setMax(1);
            progress.setProgressCompat(0, false);
            return;
        }
        valueView.setText(getString(R.string.macro_progress, Decimals.format1(consumed), goal));
        progress.setMax(goal);
        progress.setProgressCompat((int) Math.min(Math.round(consumed), goal), true);
    }

    private void attachSwipeToDelete(RecyclerView list) {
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
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                confirmDelete(adapter.getEntry(position), position);
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(list);
    }

    private void confirmDelete(DiaryEntry entry, int position) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_entry_title)
                .setMessage(getString(R.string.entry_title, entry.getName(),
                        Decimals.format1(entry.getQuantity()), adapter.unitFor(entry.getBarcode())))
                .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.delete(entry))
                .setNegativeButton(R.string.action_cancel, (d, w) -> adapter.notifyItemChanged(position))
                .setOnCancelListener(d -> adapter.notifyItemChanged(position))
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
