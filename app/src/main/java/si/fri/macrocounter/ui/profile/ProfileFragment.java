package si.fri.macrocounter.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.EnumSet;

import si.fri.macrocounter.R;
import si.fri.macrocounter.RoleNavigator;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.databinding.FragmentProfileBinding;
import si.fri.macrocounter.domain.ActivityLevel;
import si.fri.macrocounter.domain.DailyGoal;
import si.fri.macrocounter.domain.DailyGoalCalculator.InputError;
import si.fri.macrocounter.domain.Decimals;
import si.fri.macrocounter.domain.Goal;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.domain.Sex;
import si.fri.macrocounter.ui.common.SimpleTextWatcher;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Profil« (US-02) z gumbom »Odjava«. */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getLoadedProfile().observe(getViewLifecycleOwner(), event -> {
            UserProfile profile = event.consume();
            if (profile != null) {
                fill(profile);
            }
        });
        viewModel.getDailyGoal().observe(getViewLifecycleOwner(), this::showGoal);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));

        SimpleTextWatcher watcher = new SimpleTextWatcher(this::preview);
        binding.weightInput.addTextChangedListener(watcher);
        binding.heightInput.addTextChangedListener(watcher);
        binding.ageInput.addTextChangedListener(watcher);
        binding.sexGroup.addOnButtonCheckedListener((g, id, checked) -> preview());
        binding.activityGroup.addOnButtonCheckedListener((g, id, checked) -> preview());
        binding.goalGroup.addOnButtonCheckedListener((g, id, checked) -> preview());

        binding.saveButton.setOnClickListener(v -> save());
        binding.subscriptionButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_profile_to_subscription));
        binding.deleteAccountButton.setOnClickListener(v -> confirmDeleteAccount());
        viewModel.getAccountDeleted().observe(getViewLifecycleOwner(), event -> {
            if (event != null && event.consume() != null) {
                ((RoleNavigator) requireActivity()).signOut();
            }
        });
        binding.logoutButton.setOnClickListener(v -> ((RoleNavigator) requireActivity()).signOut());

        viewModel.load();
    }

    private void confirmDeleteAccount() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_account, null);
        TextInputEditText passwordInput = dialogView.findViewById(R.id.password_input);
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.delete_account_message)
                .setView(dialogView)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        viewModel.deleteAccount(passwordInput.getText() == null
                                ? "" : passwordInput.getText().toString()))
                .show();
    }

    private void fill(UserProfile p) {
        if (p.getWeightKg() != null) {
            binding.weightInput.setText(Decimals.format1(p.getWeightKg()));
        }
        if (p.getHeightCm() != null) {
            binding.heightInput.setText(Decimals.format1(p.getHeightCm()));
        }
        if (p.getAge() != null) {
            binding.ageInput.setText(String.valueOf(p.getAge()));
        }
        Sex sex = Sex.fromCode(p.getSex());
        if (sex != null) {
            binding.sexGroup.check(sex == Sex.M ? R.id.sex_m : R.id.sex_z);
        }
        ActivityLevel activity = ActivityLevel.fromCode(p.getActivity());
        if (activity == ActivityLevel.NIZKA) {
            binding.activityGroup.check(R.id.activity_low);
        } else if (activity == ActivityLevel.ZMERNA) {
            binding.activityGroup.check(R.id.activity_moderate);
        } else if (activity == ActivityLevel.VISOKA) {
            binding.activityGroup.check(R.id.activity_high);
        }
        Goal goal = Goal.fromCode(p.getGoal());
        if (goal == Goal.HUJSANJE) {
            binding.goalGroup.check(R.id.goal_lose);
        } else if (goal == Goal.VZDRZEVANJE) {
            binding.goalGroup.check(R.id.goal_maintain);
        } else if (goal == Goal.PRIDOBIVANJE) {
            binding.goalGroup.check(R.id.goal_gain);
        }
    }

    private Sex selectedSex() {
        int id = binding.sexGroup.getCheckedButtonId();
        if (id == R.id.sex_m) {
            return Sex.M;
        }
        return id == R.id.sex_z ? Sex.Z : null;
    }

    private ActivityLevel selectedActivity() {
        int id = binding.activityGroup.getCheckedButtonId();
        if (id == R.id.activity_low) {
            return ActivityLevel.NIZKA;
        }
        if (id == R.id.activity_moderate) {
            return ActivityLevel.ZMERNA;
        }
        return id == R.id.activity_high ? ActivityLevel.VISOKA : null;
    }

    private Goal selectedGoal() {
        int id = binding.goalGroup.getCheckedButtonId();
        if (id == R.id.goal_lose) {
            return Goal.HUJSANJE;
        }
        if (id == R.id.goal_maintain) {
            return Goal.VZDRZEVANJE;
        }
        return id == R.id.goal_gain ? Goal.PRIDOBIVANJE : null;
    }

    private void preview() {
        viewModel.preview(
                Decimals.parseDouble(Ui.text(binding.weightInput)),
                Decimals.parseDouble(Ui.text(binding.heightInput)),
                Decimals.parseInt(Ui.text(binding.ageInput)),
                selectedSex(), selectedActivity(), selectedGoal());
    }

    private void save() {
        Ui.clearErrors(binding.weightLayout, binding.heightLayout, binding.ageLayout);
        EnumSet<InputError> errors = viewModel.save(
                Decimals.parseDouble(Ui.text(binding.weightInput)),
                Decimals.parseDouble(Ui.text(binding.heightInput)),
                Decimals.parseInt(Ui.text(binding.ageInput)),
                selectedSex(), selectedActivity(), selectedGoal());
        if (errors.contains(InputError.WEIGHT)) {
            binding.weightLayout.setError(getString(R.string.err_weight_range,
                    Limits.WEIGHT_MIN_KG, Limits.WEIGHT_MAX_KG));
        }
        if (errors.contains(InputError.HEIGHT)) {
            binding.heightLayout.setError(getString(R.string.err_height_range,
                    Limits.HEIGHT_MIN_CM, Limits.HEIGHT_MAX_CM));
        }
        if (errors.contains(InputError.AGE)) {
            binding.ageLayout.setError(getString(R.string.err_age_range, Limits.AGE_MIN, Limits.AGE_MAX));
        }
    }

    private void showGoal(DailyGoal goal) {
        if (goal == null) {
            binding.goalCard.setVisibility(View.GONE);
            return;
        }
        binding.goalCard.setVisibility(View.VISIBLE);
        binding.goalKcalText.setText(getString(R.string.goal_kcal, goal.getKcal()));
        binding.goalProteinText.setText(getString(R.string.goal_protein, goal.getProteinG()));
        binding.goalCarbsText.setText(getString(R.string.goal_carbs, goal.getCarbsG()));
        binding.goalFatText.setText(getString(R.string.goal_fat, goal.getFatG()));
        if (goal.isRaisedToMinimum()) {
            binding.minWarningText.setText(getString(R.string.warn_min_kcal, Limits.MIN_DAILY_KCAL));
            binding.minWarningText.setVisibility(View.VISIBLE);
        } else {
            binding.minWarningText.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
