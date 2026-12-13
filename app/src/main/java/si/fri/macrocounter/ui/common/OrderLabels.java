package si.fri.macrocounter.ui.common;

import android.content.Context;

import androidx.annotation.StringRes;

import si.fri.macrocounter.R;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.data.model.OrderLine;
import si.fri.macrocounter.domain.DeliveryMethod;
import si.fri.macrocounter.domain.Money;
import si.fri.macrocounter.domain.OrderStatus;

/** Besedila za prikaz naročil. */
public final class OrderLabels {

    private OrderLabels() {
    }

    @StringRes
    public static int status(OrderStatus status) {
        if (status == null) {
            return R.string.status_novo;
        }
        switch (status) {
            case POTRJENO:
                return R.string.status_potrjeno;
            case PRIPRAVLJENO:
                return R.string.status_pripravljeno;
            case PREVZETO:
                return R.string.status_prevzeto;
            case DOSTAVLJENO:
                return R.string.status_dostavljeno;
            case ZAVRNJENO:
                return R.string.status_zavrnjeno;
            case PREKLICANO:
                return R.string.status_preklicano;
            default:
                return R.string.status_novo;
        }
    }

    @StringRes
    public static int method(DeliveryMethod method) {
        return method == DeliveryMethod.DOSTAVA ? R.string.method_delivery : R.string.method_pickup;
    }

    public static String pieces(Context context, int pieces) {
        return context.getResources().getQuantityString(R.plurals.pieces, pieces, pieces);
    }

    /** Postavke v vrsticah: »Jogurt navadni 3,2 %, 4 kosi × 0,89 €«. */
    public static String items(Context context, Order order) {
        StringBuilder sb = new StringBuilder();
        for (OrderLine line : order.getLines()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(context.getString(R.string.order_item, line.getName(),
                    pieces(context, line.getPieces()), Money.format(line.getPriceCent())));
        }
        return sb.toString();
    }
}
