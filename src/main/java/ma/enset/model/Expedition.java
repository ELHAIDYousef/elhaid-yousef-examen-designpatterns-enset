package ma.enset.model;

import java.util.ArrayList;
import java.util.List;
import ma.enset.observer.ObservateurExpedition;
import ma.enset.state.EtatExpedition;
import ma.enset.state.EtatPreparation;

/**
 *
 * @author Yousef ELHAID
 */
public class Expedition {

    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private EtatExpedition etat = new EtatPreparation();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();

    public Expedition(Colis colis) {
        this.colis = colis;
    }

    public void ajouterTroncon(Troncon t) {
        etat.ajouterTroncon(this, t);
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void setEtat(EtatExpedition e) {
        this.etat = e;
        notifierObservateurs(); // seulement après un changement d'état réussi
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    // Valide : au moins 1 tronçon, et l'arrivée de chaque tronçon = départ du suivant
    public boolean itineraireValide() {
        if (itineraire.isEmpty()) {
            return false;
        }
        for (int i = 0; i < itineraire.size() - 1; i++) {
            String arrivee = itineraire.get(i).getArrivee().getCode();
            String departSuivant = itineraire.get(i + 1).getDepart().getCode();
            if (!arrivee.equals(departSuivant)) {
                return false;
            }
        }
        return true;
    }

    // Somme des coûts de tous les tronçons (options comprises)
    public double estimerCout() {
        if (!itineraireValide()) {
            throw new IllegalStateException("Estimation impossible : itinéraire invalide");
        }
        double total = 0;
        for (Troncon t : itineraire) {
            total += t.calculerCout(colis.getPoids());
        }
        return total;
    }

    public void abonner(ObservateurExpedition o) {
        observateurs.add(o);
    }

    public void desabonner(ObservateurExpedition o) {
        observateurs.remove(o);
    }

    private void notifierObservateurs() {
        for (ObservateurExpedition o : new ArrayList<>(observateurs)) {
            o.mettreAJour(this);
        }
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return itineraire;
    }
}
