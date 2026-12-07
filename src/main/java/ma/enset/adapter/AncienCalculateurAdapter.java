package ma.enset.adapter;

import ma.enset.legacy.AncienCalculateur;
import ma.enset.strategy.PolitiqueTarifaire;

/**
 *
 * @author Yousef ELHAID
 */
public class AncienCalculateurAdapter implements PolitiqueTarifaire {

    private final AncienCalculateur ancien;

    public AncienCalculateurAdapter(AncienCalculateur ancien) {
        this.ancien = ancien;
    }

    @Override
    public double calculerCout(double poids, double distance) {
        int grammes = (int) Math.round(poids * 1000); // kg -> g, au gramme le plus proche
        long centimes = ancien.prixCentimes(grammes, distance);
        return centimes / 100.0; // centimes -> DH
    }

    @Override
    public String toString() {
        return "Ancien calculateur (adapté)";
    }
}
