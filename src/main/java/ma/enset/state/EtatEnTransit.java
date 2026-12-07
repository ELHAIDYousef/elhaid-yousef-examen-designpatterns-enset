package ma.enset.state;

import ma.enset.model.Expedition;

/**
 *
 * @author Yousef ELHAID
 */
public class EtatEnTransit implements EtatExpedition {

    @Override
    public void confirmerLivraison(Expedition e) {
        e.setEtat(new EtatLivree());
    }

    @Override
    public String getNom() {
        return "En transit";
    }
}
