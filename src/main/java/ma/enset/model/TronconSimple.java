package ma.enset.model;

/**
 *
 * @author Yousef ELHAID
 */
public class TronconSimple implements Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distance; // en km

    public TronconSimple(Site depart, Site arrivee, double distance) {
        if (distance <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive : " + distance);
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distance = distance;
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
    public String toString() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distance + " km)";
    }
}
