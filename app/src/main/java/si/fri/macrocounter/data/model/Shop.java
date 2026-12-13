package si.fri.macrocounter.data.model;

/** Dokument {@code trgovine/{trgovecUid}}; ID je enak UID-ju trgovca. */
public final class Shop {

    private final String merchantUid;
    private final String name;
    private final String address;
    private final boolean pickup;
    private final boolean delivery;

    public Shop(String merchantUid, String name, String address, boolean pickup, boolean delivery) {
        this.merchantUid = merchantUid;
        this.name = name;
        this.address = address;
        this.pickup = pickup;
        this.delivery = delivery;
    }

    public String getMerchantUid() {
        return merchantUid;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean isPickup() {
        return pickup;
    }

    public boolean isDelivery() {
        return delivery;
    }
}
