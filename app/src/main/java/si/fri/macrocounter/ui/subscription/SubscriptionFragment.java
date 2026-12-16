package si.fri.macrocounter.ui.subscription;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.FragmentSubscriptionBinding;
import si.fri.macrocounter.domain.Dates;
import si.fri.macrocounter.domain.Subscription;
import si.fri.macrocounter.domain.SubscriptionPlan;
import si.fri.macrocounter.ui.common.Event;
import si.fri.macrocounter.ui.common.Message;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Naročnina« (US-12): izbira paketa, simulirano plačilo in preklic. */
public class SubscriptionFragment extends Fragment {

    private FragmentSubscriptionBinding binding;
    private SubscriptionViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSubscriptionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SubscriptionViewModel.class);

        binding.planGroup.check(R.id.plan_month);

        viewModel.getSubscription().observe(getViewLifecycleOwner(), this::showSubscription);
        viewModel.getBusy().observe(getViewLifecycleOwner(), busy -> {
            boolean b = Boolean.TRUE.equals(busy);
            binding.progress.setVisibility(b ? View.VISIBLE : View.GONE);
            binding.payButton.setEnabled(!b);
            binding.cancelSubscriptionButton.setEnabled(!b);
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(),
                event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getCardError().observe(getViewLifecycleOwner(), (Event<Message> event) -> {
            Message message = event == null ? null : event.consume();
            if (message != null) {
                binding.cardLayout.setError(message.resolve(requireContext()));
            }
        });

        binding.payButton.setOnClickListener(v -> {
            Ui.clearErrors(binding.cardLayout);
            SubscriptionPlan plan = binding.planGroup.getCheckedButtonId() == R.id.plan_year
                    ? SubscriptionPlan.LETNA : SubscriptionPlan.MESECNA;
            viewModel.pay(plan, Ui.text(binding.cardInput));
        });
        binding.cancelSubscriptionButton.setOnClickListener(v -> viewModel.cancel());

        viewModel.load();
    }

    private void showSubscription(Subscription subscription) {
        if (subscription == null) {
            return;
        }
        boolean premium = subscription.isPremium();
        binding.statusText.setText(premium
                ? getString(R.string.sub_status_premium, Dates.format(subscription.getUntil()))
                : getString(R.string.sub_status_free));
        binding.purchaseSection.setVisibility(premium ? View.GONE : View.VISIBLE);
        binding.cancelSubscriptionButton.setVisibility(premium ? View.VISIBLE : View.GONE);
        if (premium) {
            binding.cardInput.setText("");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
