package si.fri.macrocounter.ui.common;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Objects;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.databinding.ItemOrderBinding;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.domain.OrderStatus;

/**
 * Kartice naročil. Brez poslušalca dejanj (»Moja naročila«) so samo za branje; s poslušalcem
 * (»Trgovec: Naročila«) prikažejo samo gumbe za dovoljene prehode statusa (razdelek 8.4).
 */
public class OrderAdapter extends ListAdapter<Order, OrderAdapter.ViewHolder> {

    /** Trgovec zahteva prehod naročila v podani status. */
    public interface ActionListener {
        void onAction(Order order, OrderStatus target);
    }

    /** Uporabnik zahteva preklic svojega naročila (US-11). */
    public interface CancelListener {
        void onCancel(Order order);
    }

    private static final DiffUtil.ItemCallback<Order> DIFF = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order a, @NonNull Order b) {
            return Objects.equals(a.getId(), b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order a, @NonNull Order b) {
            return a.sameContentAs(b);
        }
    };

    private final boolean merchantView;
    @Nullable
    private final ActionListener listener;
    @Nullable
    private CancelListener cancelListener;

    /**
     * @param merchantView {@code true} za trgovca (naslov kartice je kupec), sicer trgovina
     * @param listener     dejanja trgovca ali {@code null} za zaslon samo za branje
     */
    public OrderAdapter(boolean merchantView, @Nullable ActionListener listener) {
        super(DIFF);
        this.merchantView = merchantView;
        this.listener = listener;
    }

    /** Vklopi uporabnikov preklic naročila (gumb za »novo«, opomba za »potrjeno«). */
    public void setCancelListener(@Nullable CancelListener cancelListener) {
        this.cancelListener = cancelListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = getItem(position);
        ItemOrderBinding b = holder.binding;
        Context ctx = holder.itemView.getContext();
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        DeliveryMethod method = DeliveryMethod.fromCode(order.getMethod());

        b.orderTitle.setText(merchantView
                ? ctx.getString(R.string.order_customer, order.getCustomerName())
                : order.getShopName());
        b.orderStatus.setText(ctx.getString(R.string.order_status, ctx.getString(OrderLabels.status(status))));
        b.orderTerm.setText(ctx.getString(R.string.order_term, order.getTermDate()));
        b.orderMethod.setText(ctx.getString(R.string.order_method, ctx.getString(OrderLabels.method(method))));
        if (method == DeliveryMethod.DOSTAVA && order.getDeliveryAddress() != null) {
            b.orderAddress.setVisibility(View.VISIBLE);
            b.orderAddress.setText(ctx.getString(R.string.order_address, order.getDeliveryAddress()));
        } else {
            b.orderAddress.setVisibility(View.GONE);
        }
        b.orderItems.setText(OrderLabels.items(ctx, order));
        b.orderTotal.setText(ctx.getString(R.string.order_total, Money.format(order.getTotalCent())));

        List<OrderStatus> targets = listener == null || status == null
                ? java.util.Collections.<OrderStatus>emptyList()
                : status.merchantTargets(method);
        b.actions.setVisibility(targets.isEmpty() ? View.GONE : View.VISIBLE);
        bindAction(b.confirmButton, order, OrderStatus.POTRJENO, targets);
        bindAction(b.rejectButton, order, OrderStatus.ZAVRNJENO, targets);
        bindAction(b.readyButton, order, OrderStatus.PRIPRAVLJENO, targets);
        if (targets.contains(OrderStatus.PREVZETO)) {
            b.finishButton.setText(R.string.action_picked_up);
            bindAction(b.finishButton, order, OrderStatus.PREVZETO, targets);
        } else {
            b.finishButton.setText(R.string.action_delivered);
            bindAction(b.finishButton, order, OrderStatus.DOSTAVLJENO, targets);
        }

        boolean userView = !merchantView && cancelListener != null;
        boolean cancellable = userView && status == OrderStatus.NOVO;
        b.cancelOrderButton.setVisibility(cancellable ? View.VISIBLE : View.GONE);
        b.cancelOrderButton.setOnClickListener(cancellable ? v -> cancelListener.onCancel(order) : null);
        b.lockNote.setVisibility(userView && status == OrderStatus.POTRJENO ? View.VISIBLE : View.GONE);
    }

    private void bindAction(View button, Order order, OrderStatus target, List<OrderStatus> allowed) {
        boolean visible = allowed.contains(target);
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        button.setOnClickListener(visible && listener != null ? v -> listener.onAction(order, target) : null);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOrderBinding binding;

        ViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
