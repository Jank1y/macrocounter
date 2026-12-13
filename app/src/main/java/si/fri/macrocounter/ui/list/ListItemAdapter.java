package si.fri.macrocounter.ui.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.databinding.ItemListItemBinding;
import si.fri.macrocounter.ui.common.OrderLabels;

/** Postavke nakupovalnega seznama: »Jogurt navadni 3,2 %, 4 kosi«. */
public class ListItemAdapter extends ListAdapter<ListItem, ListItemAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<ListItem> DIFF = new DiffUtil.ItemCallback<ListItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ListItem a, @NonNull ListItem b) {
            return Objects.equals(a.getBarcode(), b.getBarcode());
        }

        @Override
        public boolean areContentsTheSame(@NonNull ListItem a, @NonNull ListItem b) {
            return a.sameContentAs(b);
        }
    };

    public ListItemAdapter() {
        super(DIFF);
    }

    public ListItem getListItem(int position) {
        return getItem(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemListItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ListItem item = getItem(position);
        Context ctx = holder.itemView.getContext();
        holder.binding.itemText.setText(ctx.getString(R.string.list_item, item.getName(),
                OrderLabels.pieces(ctx, item.getPieces())));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemListItemBinding binding;

        ViewHolder(ItemListItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
