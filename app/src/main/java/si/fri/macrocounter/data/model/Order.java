package si.fri.macrocounter.data.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Dokument {@code narocila/{narociloId}}. */
public final class Order {

    private final String id;
    private final String userUid;
    private final String merchantUid;
    private final String customerName;
    private final String shopName;
    private final String method;
    private final String deliveryAddress;
    private final String termDate;
    private final String status;
    private final List<OrderLine> lines;
    private final int totalCent;

    public Order(String id, String userUid, String merchantUid, String customerName, String shopName,
                 String method, String deliveryAddress, String termDate, String status,
                 List<OrderLine> lines, int totalCent) {
        this.id = id;
        this.userUid = userUid;
        this.merchantUid = merchantUid;
        this.customerName = customerName;
        this.shopName = shopName;
        this.method = method;
        this.deliveryAddress = deliveryAddress;
        this.termDate = termDate;
        this.status = status;
        this.lines = Collections.unmodifiableList(lines);
        this.totalCent = totalCent;
    }

    public String getId() {
        return id;
    }

    public String getUserUid() {
        return userUid;
    }

    public String getMerchantUid() {
        return merchantUid;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getShopName() {
        return shopName;
    }

    public String getMethod() {
        return method;
    }

    /** Naslov dostave ali {@code null} pri prevzemu. */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getTermDate() {
        return termDate;
    }

    public String getStatus() {
        return status;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public int getTotalCent() {
        return totalCent;
    }

    public boolean sameContentAs(Order other) {
        return Objects.equals(id, other.id)
                && Objects.equals(status, other.status)
                && totalCent == other.totalCent
                && Objects.equals(termDate, other.termDate);
    }
}
