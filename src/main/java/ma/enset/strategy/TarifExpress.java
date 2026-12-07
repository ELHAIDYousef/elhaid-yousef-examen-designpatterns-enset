package ma.enset.strategy;

/**
 *
 * @author Yousef ELHAID
 */
public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double calculerCout(double poids, double distance) {
        return 10 + 0.12 * distance + 2 * poids;
    }

    @Override
    public String toString() {
        return "Express";
    }
}
