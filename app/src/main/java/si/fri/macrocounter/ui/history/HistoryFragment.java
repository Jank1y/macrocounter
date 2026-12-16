package si.fri.macrocounter.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import java.time.format.DateTimeFormatter;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.FragmentHistoryBinding;
import si.fri.macrocounter.databinding.ItemHistoryDayBinding;
import si.fri.macrocounter.domain.DayTotals;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.HistoryAggregator;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Zgodovina« (US-06): seznam dni, v različici Premium še izbira obdobja in graf. */
public class HistoryFragment extends Fragment {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("d. M. yyyy");

    private FragmentHistoryBinding binding;
    private HistoryViewModel viewModel;
    private HistoryViewModel.State state;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        binding.periodGroup.check(R.id.period_30);
        binding.periodGroup.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) {
                render();
            }
        });
        binding.upsellButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_history_to_subscription));

        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            state = s;
            render();
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            binding.progress.setVisibility(View.GONE);
            Ui.snackbar(binding.getRoot(), event);
        });
        // Ob vsakem odprtju zaslona se zgodovina prebere znova (naročnina se lahko spremeni).
        viewModel.load();
    }

    private void render() {
        if (binding == null) {
            return;
        }
        binding.daysContainer.removeAllViews();
        if (state == null) {
            binding.progress.setVisibility(View.VISIBLE);
            binding.periodGroup.setVisibility(View.GONE);
            binding.chartTitle.setVisibility(View.GONE);
            binding.chart.setVisibility(View.GONE);
            binding.goalLegend.setVisibility(View.GONE);
            binding.upsellCard.setVisibility(View.GONE);
            return;
        }
        binding.progress.setVisibility(View.GONE);

        boolean premium = state.premium;
        int shown = premium && binding.periodGroup.getCheckedButtonId() == R.id.period_30
                ? HistoryViewModel.PREMIUM_DAYS : HistoryViewModel.FREE_DAYS;
        List<DayTotals> days = state.days.subList(0, Math.min(shown, state.days.size()));

        binding.periodGroup.setVisibility(premium ? View.VISIBLE : View.GONE);
        binding.chartTitle.setVisibility(premium ? View.VISIBLE : View.GONE);
        binding.chart.setVisibility(premium ? View.VISIBLE : View.GONE);
        binding.upsellCard.setVisibility(premium ? View.GONE : View.VISIBLE);
        if (premium) {
            binding.chart.setData(HistoryAggregator.oldestFirst(days), state.goalKcal);
        }
        if (premium && state.goalKcal != null) {
            binding.goalLegend.setText(getString(R.string.history_goal_legend, state.goalKcal));
            binding.goalLegend.setVisibility(View.VISIBLE);
        } else {
            binding.goalLegend.setVisibility(View.GONE);
        }

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (DayTotals day : days) {
            ItemHistoryDayBinding item = ItemHistoryDayBinding.inflate(inflater, binding.daysContainer, false);
            item.dayDate.setText(day.getDate().format(DAY_FORMAT));
            item.dayKcal.setText(getString(R.string.history_day_kcal,
                    String.valueOf(Math.round(day.getTotals().getKcal()))));
            if (day.hasEntries()) {
                item.dayMacros.setText(getString(R.string.history_day_macros,
                        Decimals.format1(day.getTotals().getProtein()),
                        Decimals.format1(day.getTotals().getCarbs()),
                        Decimals.format1(day.getTotals().getFat())));
            } else {
                item.dayMacros.setText(R.string.history_no_entries);
            }
            binding.daysContainer.addView(item.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
