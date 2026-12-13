package si.fri.macrocounter.ui.order;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.ItemOrderLineBinding;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.domain.ShoppingListMatcher.Label;
import si.fri.macrocounter.domain.ShoppingListMatcher.MatchedLine;
import si.fri.macrocounter.ui.common.OrderLabels;

/** Postavke na zaslonu »Naročilo« z oznakama »Na voljo samo n« in »ni v ponudbi«. */
public class OrderLineAdapter extends ListAdapter<MatchedLine, OrderLineAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<MatchedLine> DIFF = new DiffUtil.ItemCallback<MatchedLine>() {
        @Override
        public boolean areItemsTheSame(@NonNull MatchedLine a, @NonNull MatchedLine b) {
            return a.getListLine().getBarcode().equals(b.getListLine().getBarcode());
        }

        @Override
        public boolean areContentsTheSame(@NonNull MatchedLine a, @NonNull MatchedLine b) {
            return a.getLabel() == b.getLabel()
                    && a.getOrderedPieces() == b.getOrderedPieces()
                    && a.getLineTotalCent() == b.getLineTotalCent()
                    && a.getAvailable() == b.getAvailable();
        }
    };

    public OrderLineAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemOrderLineBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MatchedLine line = getItem(position);
        Context ctx = holder.itemView.getContext();
        ItemOrderLineBinding b = holder.binding;
        b.lineName.setText(line.getListLine().getName());
        if (line.isOrdered()) {
            b.lineDetail.setVisibility(View.VISIBLE);
            b.lineDetail.setText(ctx.getString(R.string.order_line_price,
                    OrderLabels.pieces(ctx, line.getOrderedPieces()),
                    Money.format(line.getOffer().getPriceCent()),
                    Money.format(line.getLineTotalCent())));
        } else {
            b.lineDetail.setVisibility(View.GONE);
        }
        if (line.getLabel() == Label.NOT_IN_OFFER) {
            b.lineLabel.setVisibility(View.VISIBLE);
            b.lineLabel.setText(R.string.label_not_in_offer);
        } else if (line.getLabel() == Label.ONLY_AVAILABLE) {
            b.lineLabel.setVisibility(View.VISIBLE);
            b.lineLabel.setText(ctx.getString(R.string.label_only_n, line.getAvailable()));
        } else {
            b.lineLabel.setVisibility(View.GONE);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOrderLineBinding binding;

        ViewHolder(ItemOrderLineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
