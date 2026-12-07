package ma.enset.model;

import ma.enset.strategy.PolitiqueTarifaire;

/**
 *
 * @author Yousef ELHAID
 */
public interface Troncon {

    Site getDepart();

    Site getArrivee();

    double getDistance();

    void setPolitique(PolitiqueTarifaire p);

    double calculerCout(double poids);
}
