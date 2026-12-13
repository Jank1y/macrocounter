package si.fri.macrocounter.data.model;

/**
 * Podatki obrazca »Registracija«. Geslo je samo v pomnilniku za klic Firebase Authentication
 * in se nikamor ne shrani (NFR-05).
 */
public final class Registration {

    private final String name;
    private final String email;
    private final String password;
    private final String role;
    private final String shopName;
    private final String shopAddress;
    private final boolean pickup;
    private final boolean delivery;

    public Registration(String name, String email, String password, String role,
                        String shopName, String shopAddress, boolean pickup, boolean delivery) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.shopName = shopName;
        this.shopAddress = shopAddress;
        this.pickup = pickup;
        this.delivery = delivery;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getShopName() {
        return shopName;
    }

    public String getShopAddress() {
        return shopAddress;
    }

    public boolean isPickup() {
        return pickup;
    }

    public boolean isDelivery() {
        return delivery;
    }
}
