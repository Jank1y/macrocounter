package si.fri.macrocounter.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import si.fri.macrocounter.R;
import si.fri.macrocounter.RoleNavigator;
import si.fri.macrocounter.data.model.Registration;
import si.fri.macrocounter.databinding.FragmentRegisterBinding;
import si.fri.macrocounter.domain.Limits;
import si.fri.macrocounter.domain.Role;
import si.fri.macrocounter.ui.common.Ui;

/**
 * Zaslon »Registracija« (US-01). Trgovec vnese še naziv trgovine, naslov in način,
 * kar ustvari dokument {@code trgovine/{uid}}.
 */
public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.roleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> updateMerchantSection());
        updateMerchantSection();
        binding.createButton.setOnClickListener(v -> attemptRegister());

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            binding.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
            binding.createButton.setEnabled(!busy);
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getSignedInRole().observe(getViewLifecycleOwner(), event -> {
            String role = event.consume();
            if (role != null) {
                // Uporabnik po registraciji odpre »Profil«, trgovec »Ponudba« (US-01).
                ((RoleNavigator) requireActivity()).openRoleHome(role, Role.UPORABNIK.getCode().equals(role));
            }
        });
    }

    private boolean isMerchant() {
        return binding.roleGroup.getCheckedButtonId() == R.id.role_merchant;
    }

    private void updateMerchantSection() {
        binding.merchantSection.setVisibility(isMerchant() ? View.VISIBLE : View.GONE);
    }

    private void attemptRegister() {
        Ui.clearErrors(binding.nameLayout, binding.emailLayout, binding.passwordLayout,
                binding.shopNameLayout, binding.shopAddressLayout);
        binding.methodsError.setVisibility(View.GONE);

        String name = Ui.text(binding.nameInput);
        String email = Ui.text(binding.emailInput);
        String password = binding.passwordInput.getText() == null ? "" : binding.passwordInput.getText().toString();
        boolean merchant = isMerchant();
        String shopName = Ui.text(binding.shopNameInput);
        String shopAddress = Ui.text(binding.shopAddressInput);
        boolean pickup = binding.pickupCheck.isChecked();
        boolean delivery = binding.deliveryCheck.isChecked();

        boolean valid = true;
        if (name.isEmpty()) {
            binding.nameLayout.setError(getString(R.string.err_required));
            valid = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError(getString(R.string.err_email_invalid));
            valid = false;
        }
        if (password.length() < Limits.PASSWORD_MIN_LENGTH) {
            binding.passwordLayout.setError(getString(R.string.err_password_short, Limits.PASSWORD_MIN_LENGTH));
            valid = false;
        }
        if (merchant) {
            if (shopName.isEmpty()) {
                binding.shopNameLayout.setError(getString(R.string.err_required));
                valid = false;
            }
            if (shopAddress.isEmpty()) {
                binding.shopAddressLayout.setError(getString(R.string.err_required));
                valid = false;
            }
            if (!pickup && !delivery) {
                binding.methodsError.setVisibility(View.VISIBLE);
                valid = false;
            }
        }
        if (!valid) {
            return;
        }
        String role = merchant ? Role.TRGOVEC.getCode() : Role.UPORABNIK.getCode();
        viewModel.register(new Registration(name, email, password, role,
                merchant ? shopName : null, merchant ? shopAddress : null,
                merchant && pickup, merchant && delivery));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
