package ma.enset.state;

import ma.enset.model.Expedition;
import ma.enset.model.Troncon;

/**
 *
 * @author Yousef ELHAID
 */
public interface EtatExpedition {

    // Par défaut, toute opération est refusée ; chaque état redéfinit ce qu'il autorise
    default void ajouterTroncon(Expedition e, Troncon t) {
        throw refus("ajouterTroncon");
    }

    default void expedier(Expedition e) {
        throw refus("expedier");
    }

    default void confirmerLivraison(Expedition e) {
        throw refus("confirmerLivraison");
    }

    String getNom();

    private IllegalStateException refus(String operation) {
        return new IllegalStateException("Refusé : " + operation + "() impossible dans l'état " + getNom());
    }
}
