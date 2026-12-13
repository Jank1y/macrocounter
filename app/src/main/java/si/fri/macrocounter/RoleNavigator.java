package si.fri.macrocounter;

/**
 * Preklop navigacijskega grafa glede na vlogo. Implementira ga {@link MainActivity}.
 */
public interface RoleNavigator {

    /**
     * Odpre graf za vlogo ({@code uporabnik} ali {@code trgovec}).
     *
     * @param roleCode    vrednost polja {@code users/{uid}.vloga}
     * @param openProfile po registraciji uporabnika se odpre zaslon »Profil« (US-01)
     */
    void openRoleHome(String roleCode, boolean openProfile);

    /** Odjavi uporabnika in odpre zaslon »Prijava«. */
    void signOut();
}
