package ma.enset.decorator;

import ma.enset.model.Site;
import ma.enset.model.Troncon;
import ma.enset.strategy.PolitiqueTarifaire;

/**
 *
 * @author Yousef ELHAID
 */
public abstract class OptionTroncon implements Troncon {

    protected final Troncon troncon;

    protected OptionTroncon(Troncon troncon) {
        this.troncon = troncon;
    }

    // Les 5 méthodes sont déléguées au tronçon enveloppé ; les options redéfinissent calculerCout
    @Override
    public Site getDepart() {
        return troncon.getDepart();
    }

    @Override
    public Site getArrivee() {
        return troncon.getArrivee();
    }

    @Override
    public double getDistance() {
        return troncon.getDistance();
    }

    @Override
    public void setPolitique(PolitiqueTarifaire p) {
        troncon.setPolitique(p);
    }

    @Override
    public double calculerCout(double poids) {
        return troncon.calculerCout(poids);
    }
}
