package si.fri.macrocounter.domain;

import java.util.Collections;
import java.util.List;

/**
 * Status naročila in prehodi, ki jih sme izvesti trgovec (razdelek 8.4).
 * Novo → Potrjeno ali Zavrnjeno; Potrjeno → Pripravljeno; Pripravljeno → Prevzeto (prevzem)
 * ali Dostavljeno (dostava). Preskoki niso dovoljeni.
 */
public enum OrderStatus {
    NOVO("novo"),
    POTRJENO("potrjeno"),
    PRIPRAVLJENO("pripravljeno"),
    PREVZETO("prevzeto"),
    DOSTAVLJENO("dostavljeno"),
    ZAVRNJENO("zavrnjeno"),
    PREKLICANO("preklicano");

    private final String code;

    OrderStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static OrderStatus fromCode(String code) {
        for (OrderStatus s : values()) {
            if (s.code.equals(code)) {
                return s;
            }
        }
        return null;
    }

    /** Statusi, v katere sme trgovec prestaviti naročilo iz tega statusa. */
    public List<OrderStatus> merchantTargets(DeliveryMethod method) {
        switch (this) {
            case NOVO:
                return java.util.Arrays.asList(POTRJENO, ZAVRNJENO);
            case POTRJENO:
                return Collections.singletonList(PRIPRAVLJENO);
            case PRIPRAVLJENO:
                if (method == DeliveryMethod.PREVZEM) {
                    return Collections.singletonList(PREVZETO);
                }
                if (method == DeliveryMethod.DOSTAVA) {
                    return Collections.singletonList(DOSTAVLJENO);
                }
                return Collections.emptyList();
            default:
                return Collections.emptyList();
        }
    }

    public boolean canMerchantChangeTo(OrderStatus target, DeliveryMethod method) {
        return merchantTargets(method).contains(target);
    }
}
