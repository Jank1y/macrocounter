package si.fri.macrocounter.ui.home;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.databinding.ItemEntryBinding;
import si.fri.macrocounter.domain.Decimals;

/** Seznam današnjih vnosov na zaslonu »Domov«. */
public class EntryAdapter extends ListAdapter<DiaryEntry, EntryAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<DiaryEntry> DIFF = new DiffUtil.ItemCallback<DiaryEntry>() {
        @Override
        public boolean areItemsTheSame(@NonNull DiaryEntry a, @NonNull DiaryEntry b) {
            return Objects.equals(a.getId(), b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull DiaryEntry a, @NonNull DiaryEntry b) {
            return a.sameContentAs(b);
        }
    };

    private Map<String, String> units = Collections.emptyMap();

    public EntryAdapter() {
        super(DIFF);
    }

    /** Enote izdelkov (g ali ml) po črtni kodi za prikaz količine. */
    public void setUnits(Map<String, String> units) {
        this.units = units == null ? Collections.<String, String>emptyMap() : units;
        notifyItemRangeChanged(0, getItemCount());
    }

    public DiaryEntry getEntry(int position) {
        return getItem(position);
    }

    public String unitFor(String barcode) {
        String unit = units.get(barcode);
        return unit == null ? Product.UNIT_G : unit;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemEntryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DiaryEntry entry = getItem(position);
        String unit = unitFor(entry.getBarcode());
        holder.binding.entryName.setText(holder.itemView.getContext().getString(R.string.entry_title,
                entry.getName(), Decimals.format1(entry.getQuantity()), unit));
        holder.binding.entryKcal.setText(holder.itemView.getContext().getString(R.string.entry_kcal,
                Decimals.format1(entry.getValues().getKcal())));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemEntryBinding binding;

        ViewHolder(ItemEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
