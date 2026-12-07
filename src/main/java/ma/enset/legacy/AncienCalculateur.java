package ma.enset.legacy;

/**
 *
 * @author Yousef ELHAID
 */
public class AncienCalculateur {

    // Formule non définie dans l'énoncé : valeur de démo
    public static final long PRIX_DEMO_CENTIMES = 1550;

    public long prixCentimes(int poidsGrammes, double distanceKm) {
        System.out.println("[Ancien calculateur] prixCentimes(poidsGrammes=" + poidsGrammes
                + ", distanceKm=" + distanceKm + ") -> " + PRIX_DEMO_CENTIMES
                + " centimes (formule non définie dans l'énoncé : valeur de démo)");
        return PRIX_DEMO_CENTIMES;
    }
}
