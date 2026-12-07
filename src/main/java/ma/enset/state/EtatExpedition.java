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
        throw new IllegalStateException("Refusé : ajouterTroncon() impossible dans l'état " + getNom());
    }

    default void expedier(Expedition e) {
        throw new IllegalStateException("Refusé : expedier() impossible dans l'état " + getNom());
    }

    default void confirmerLivraison(Expedition e) {
        throw new IllegalStateException("Refusé : confirmerLivraison() impossible dans l'état " + getNom());
    }

    String getNom();
}
