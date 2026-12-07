package ma.enset;

import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.Troncon;
import ma.enset.model.TronconSimple;
import ma.enset.model.TypeSite;

/**
 *
 * @author Yousef ELHAID
 */
public class Application {

    static final Site CAS = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    static final Site RAB = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    static final Site KEN = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

    // Figure 1 : COL-001 (2 kg), CAS -> RAB 90 km, RAB -> KEN 45 km
    static Expedition figure1() {
        Expedition e = new Expedition(new Colis("COL-001", 2.0));
        e.ajouterTroncon(new TronconSimple(CAS, RAB, 90));
        e.ajouterTroncon(new TronconSimple(RAB, KEN, 45));
        return e;
    }

    public static void main(String[] args) {
        Expedition e = figure1();
        System.out.println("Colis : " + e.getColis());
        System.out.println("Itinéraire :");
        for (Troncon t : e.getItineraire()) {
            System.out.println("  " + t);
        }
        System.out.println("Valide ? : " + e.itineraireValide());
    }
}
