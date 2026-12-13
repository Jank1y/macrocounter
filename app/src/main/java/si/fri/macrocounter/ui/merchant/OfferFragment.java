package si.fri.macrocounter.ui.merchant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import java.util.ArrayList;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.databinding.FragmentOfferBinding;
import si.fri.macrocounter.ui.common.Ui;

/** Zaslon »Trgovec: Ponudba«: seznam izdelkov s ceno in zalogo, »+« doda nov izdelek. */
public class OfferFragment extends Fragment {

    private FragmentOfferBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOfferBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OfferViewModel viewModel = new ViewModelProvider(this).get(OfferViewModel.class);
        OfferAdapter adapter = new OfferAdapter(this::openEditor);
        binding.offersList.setAdapter(adapter);

        binding.addFab.setOnClickListener(v -> openEditor(null));
        viewModel.getOffers().observe(getViewLifecycleOwner(), offers -> {
            binding.progress.setVisibility(offers == null ? View.VISIBLE : View.GONE);
            binding.emptyText.setVisibility(offers != null && offers.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.submitList(offers == null ? null : new ArrayList<>(offers));
        });
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> Ui.snackbar(binding.getRoot(), event));
        viewModel.start();
    }

    private void openEditor(@Nullable Offer offer) {
        Bundle args = new Bundle();
        args.putString(OfferEditFragment.ARG_OFFER_ID, offer == null ? null : offer.getId());
        NavHostFragment.findNavController(this).navigate(R.id.action_offer_to_offerEdit, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
