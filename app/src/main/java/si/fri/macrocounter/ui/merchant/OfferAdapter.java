package si.fri.macrocounter.ui.merchant;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.databinding.ItemOfferBinding;
import si.fri.macrocounter.domain.Money;

/** Seznam izdelkov v ponudbi trgovca s ceno in zalogo. */
public class OfferAdapter extends ListAdapter<Offer, OfferAdapter.ViewHolder> {

    public interface OnOfferClick {
        void onClick(Offer offer);
    }

    private static final DiffUtil.ItemCallback<Offer> DIFF = new DiffUtil.ItemCallback<Offer>() {
        @Override
        public boolean areItemsTheSame(@NonNull Offer a, @NonNull Offer b) {
            return Objects.equals(a.getId(), b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Offer a, @NonNull Offer b) {
            return a.sameContentAs(b);
        }
    };

    private final OnOfferClick listener;

    public OfferAdapter(OnOfferClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemOfferBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Offer offer = getItem(position);
        holder.binding.offerName.setText(offer.getName());
        holder.binding.offerBarcode.setText(offer.getBarcode());
        holder.binding.offerPriceStock.setText(holder.itemView.getContext().getString(
                R.string.offer_price_stock, Money.format(offer.getPriceCent()), offer.getStock()));
        holder.binding.offerInactive.setVisibility(offer.isActive() ? View.GONE : View.VISIBLE);
        holder.binding.getRoot().setOnClickListener(v -> listener.onClick(offer));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOfferBinding binding;

        ViewHolder(ItemOfferBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
