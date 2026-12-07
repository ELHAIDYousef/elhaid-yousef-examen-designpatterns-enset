package ma.enset.model;

/**
 *
 * @author Yousef ELHAID
 */
public class Colis {

    private final String reference;
    private final double poids; // en kg

    public Colis(String reference, double poids) {
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif : " + poids);
        }
        this.reference = reference;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }

    @Override
    public String toString() {
        return reference + " (" + poids + " kg)";
    }
}
