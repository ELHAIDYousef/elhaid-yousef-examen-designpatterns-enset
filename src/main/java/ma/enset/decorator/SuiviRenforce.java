package ma.enset.decorator;

import ma.enset.model.Troncon;

/**
 *
 * @author Yousef ELHAID
 */
public class SuiviRenforce extends OptionTroncon {

    public SuiviRenforce(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poids) {
        return troncon.calculerCout(poids) + 3.0;
    }

    @Override
    public String toString() {
        return troncon + " + suivi renforcé";
    }
}
