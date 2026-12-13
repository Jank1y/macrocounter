package si.fri.macrocounter.ui.merchant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import si.fri.macrocounter.R;
import si.fri.macrocounter.RoleNavigator;
import si.fri.macrocounter.databinding.FragmentMerchantProfileBinding;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Profil« trgovca z gumbom »Odjava«. */
public class MerchantProfileFragment extends Fragment {

    private FragmentMerchantProfileBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMerchantProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MerchantProfileViewModel viewModel = new ViewModelProvider(this).get(MerchantProfileViewModel.class);

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.getProfile().observe(getViewLifecycleOwner(), p -> {
            binding.nameText.setText(getString(R.string.profile_name, p.getName()));
            binding.emailText.setText(getString(R.string.profile_email, p.getEmail()));
        });
        viewModel.getShop().observe(getViewLifecycleOwner(), shop -> {
            binding.shopText.setText(getString(R.string.profile_shop, shop.getName()));
            binding.addressText.setText(getString(R.string.profile_address, shop.getAddress()));
            List<String> methods = new ArrayList<>();
            if (shop.isPickup()) {
                methods.add(getString(R.string.method_pickup));
            }
            if (shop.isDelivery()) {
                methods.add(getString(R.string.method_delivery));
            }
            binding.methodsText.setText(getString(R.string.profile_methods, String.join(", ", methods)));
        });
        binding.logoutButton.setOnClickListener(v -> ((RoleNavigator) requireActivity()).signOut());
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
