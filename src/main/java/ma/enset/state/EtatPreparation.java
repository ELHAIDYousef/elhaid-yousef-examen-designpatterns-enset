package ma.enset.state;

import ma.enset.model.Expedition;
import ma.enset.model.Troncon;

/**
 *
 * @author Yousef ELHAID
 */
public class EtatPreparation implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition e, Troncon t) {
        e.getItineraire().add(t);
    }

    @Override
    public void expedier(Expedition e) {
        if (!e.itineraireValide()) {
            throw new IllegalStateException("Refusé : expedier() impossible, itinéraire invalide");
        }
        e.setEtat(new EtatEnTransit());
    }

    @Override
    public String getNom() {
        return "Préparation";
    }
}
