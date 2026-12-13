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
import androidx.navigation.fragment.NavHostFragment;

import si.fri.macrocounter.R;
import si.fri.macrocounter.RoleNavigator;
import si.fri.macrocounter.databinding.FragmentLoginBinding;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Prijava« (US-01). */
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.registerButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_register));

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            binding.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
            binding.loginButton.setEnabled(!busy);
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getSignedInRole().observe(getViewLifecycleOwner(), event -> {
            String role = event.consume();
            if (role != null) {
                ((RoleNavigator) requireActivity()).openRoleHome(role, false);
            }
        });
    }

    private void attemptLogin() {
        Ui.clearErrors(binding.emailLayout, binding.passwordLayout);
        String email = Ui.text(binding.emailInput);
        String password = binding.passwordInput.getText() == null ? "" : binding.passwordInput.getText().toString();
        boolean valid = true;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError(getString(R.string.err_email_invalid));
            valid = false;
        }
        if (password.isEmpty()) {
            binding.passwordLayout.setError(getString(R.string.err_required));
            valid = false;
        }
        if (valid) {
            viewModel.login(email, password);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
