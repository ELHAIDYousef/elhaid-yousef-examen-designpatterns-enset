package ma.enset.model;

import ma.enset.strategy.PolitiqueTarifaire;

/**
 *
 * @author Yousef ELHAID
 */
public class TronconSimple implements Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distance; // en km
    private PolitiqueTarifaire politique;

    public TronconSimple(Site depart, Site arrivee, double distance, PolitiqueTarifaire politique) {
        if (distance <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive : " + distance);
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distance = distance;
        this.politique = politique;
    }

    @Override
    public Site getDepart() {
        return depart;
    }

    @Override
    public Site getArrivee() {
        return arrivee;
    }

    @Override
    public double getDistance() {
        return distance;
    }

    @Override
    public void setPolitique(PolitiqueTarifaire p) {
        this.politique = p;
    }

    @Override
    public double calculerCout(double poids) {
        return politique.calculerCout(poids, distance);
    }

    @Override
    public String toString() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distance + " km, " + politique + ")";
    }
}
