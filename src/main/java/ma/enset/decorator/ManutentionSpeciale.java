package ma.enset.decorator;

import ma.enset.model.Troncon;

/**
 *
 * @author Yousef ELHAID
 */
public class ManutentionSpeciale extends OptionTroncon {

    public ManutentionSpeciale(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poids) {
        return troncon.calculerCout(poids) + 7.0;
    }

    @Override
    public String toString() {
        return troncon + " + manutention spéciale";
    }
}
