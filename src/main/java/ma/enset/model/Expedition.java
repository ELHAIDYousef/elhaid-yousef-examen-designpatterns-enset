package ma.enset.model;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public class Expedition {

    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();

    public Expedition(Colis colis) {
        this.colis = colis;
    }

    public void ajouterTroncon(Troncon t) {
        itineraire.add(t);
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

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return itineraire;
    }
}
