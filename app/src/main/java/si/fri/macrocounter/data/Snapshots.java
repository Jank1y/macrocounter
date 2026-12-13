package si.fri.macrocounter.data;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import si.fri.macrocounter.data.model.DiaryEntry;
import si.fri.macrocounter.data.model.ListItem;
import si.fri.macrocounter.data.model.Offer;
import si.fri.macrocounter.data.model.Order;
import si.fri.macrocounter.data.model.OrderLine;
import si.fri.macrocounter.data.model.Product;
import si.fri.macrocounter.data.model.Shop;
import si.fri.macrocounter.data.model.UserProfile;
import si.fri.macrocounter.domain.NutritionValues;

/** Pretvorba dokumentov Firestore v modele. */
final class Snapshots {

    private Snapshots() {
    }

    static double num(DocumentSnapshot s, String field) {
        Double v = s.getDouble(field);
        return v == null ? 0 : v;
    }

    static int integer(DocumentSnapshot s, String field) {
        Long v = s.getLong(field);
        return v == null ? 0 : v.intValue();
    }

    static Integer integerOrNull(DocumentSnapshot s, String field) {
        Long v = s.getLong(field);
        return v == null ? null : v.intValue();
    }

    static boolean bool(DocumentSnapshot s, String field) {
        return Boolean.TRUE.equals(s.getBoolean(field));
    }

    static int intOf(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    static UserProfile profile(DocumentSnapshot s) {
        return new UserProfile(
                s.getId(),
                s.getString(Fields.ROLE),
                s.getString(Fields.EMAIL),
                s.getString(Fields.NAME),
                s.getDouble(Fields.WEIGHT),
                s.getDouble(Fields.HEIGHT),
                integerOrNull(s, Fields.AGE),
                s.getString(Fields.SEX),
                s.getString(Fields.ACTIVITY),
                s.getString(Fields.GOAL),
                integerOrNull(s, Fields.GOAL_KCAL),
                integerOrNull(s, Fields.GOAL_PROTEIN),
                integerOrNull(s, Fields.GOAL_FAT),
                integerOrNull(s, Fields.GOAL_CARBS));
    }

    static Product product(DocumentSnapshot s) {
        String unit = s.getString(Fields.UNIT);
        return new Product(
                s.getId(),
                s.getString(Fields.NAME),
                num(s, Fields.KCAL100),
                num(s, Fields.PROTEIN100),
                num(s, Fields.CARBS100),
                num(s, Fields.FAT100),
                unit == null ? Product.UNIT_G : unit);
    }

    static DiaryEntry entry(DocumentSnapshot s) {
        return new DiaryEntry(
                s.getId(),
                s.getString(Fields.DATE),
                s.getString(Fields.BARCODE),
                s.getString(Fields.NAME),
                num(s, Fields.QUANTITY),
                new NutritionValues(
                        num(s, Fields.KCAL),
                        num(s, Fields.PROTEIN),
                        num(s, Fields.CARBS),
                        num(s, Fields.FAT)));
    }

    static ListItem listItem(DocumentSnapshot s) {
        return new ListItem(s.getId(), s.getString(Fields.NAME), integer(s, Fields.PIECES));
    }

    static Shop shop(DocumentSnapshot s) {
        return new Shop(
                s.getId(),
                s.getString(Fields.SHOP_NAME),
                s.getString(Fields.SHOP_ADDRESS),
                bool(s, Fields.PICKUP),
                bool(s, Fields.DELIVERY));
    }

    static Offer offer(DocumentSnapshot s) {
        return new Offer(
                s.getId(),
                s.getString(Fields.BARCODE),
                s.getString(Fields.OFFER_NAME),
                integer(s, Fields.PRICE_CENT),
                integer(s, Fields.STOCK),
                bool(s, Fields.ACTIVE));
    }

    static List<OrderLine> orderLines(DocumentSnapshot s) {
        List<OrderLine> lines = new ArrayList<>();
        Object raw = s.get(Fields.LINES);
        if (raw instanceof List) {
            for (Object item : (List<?>) raw) {
                if (item instanceof Map) {
                    Map<?, ?> m = (Map<?, ?>) item;
                    lines.add(new OrderLine(
                            (String) m.get(Fields.OFFER_ID),
                            (String) m.get(Fields.BARCODE),
                            (String) m.get(Fields.OFFER_NAME),
                            intOf(m.get(Fields.PRICE_CENT)),
                            intOf(m.get(Fields.PIECES))));
                }
            }
        }
        return lines;
    }

    static Order order(DocumentSnapshot s) {
        return new Order(
                s.getId(),
                s.getString(Fields.USER_UID),
                s.getString(Fields.MERCHANT_UID),
                s.getString(Fields.CUSTOMER_NAME),
                s.getString(Fields.SHOP_NAME_COPY),
                s.getString(Fields.METHOD),
                s.getString(Fields.DELIVERY_ADDRESS),
                s.getString(Fields.TERM_DATE),
                s.getString(Fields.STATUS),
                orderLines(s),
                integer(s, Fields.TOTAL_CENT));
    }
}
