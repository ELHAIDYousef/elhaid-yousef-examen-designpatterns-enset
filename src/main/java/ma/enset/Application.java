package ma.enset;

import java.util.List;
import java.util.Locale;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.Troncon;
import ma.enset.model.TronconSimple;
import ma.enset.model.TypeSite;
import ma.enset.strategy.TarifExpress;
import ma.enset.strategy.TarifStandard;

/**
 *
 * @author Yousef ELHAID
 */
public class Application {

    static final Site CAS = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    static final Site RAB = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    static final Site KEN = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

    // Figure 1 : COL-001 (2 kg), CAS -> RAB 90 km (Standard), RAB -> KEN 45 km (Express)
    static Expedition figure1() {
        Expedition e = new Expedition(new Colis("COL-001", 2.0));
        e.ajouterTroncon(new TronconSimple(CAS, RAB, 90, new TarifStandard()));
        e.ajouterTroncon(new TronconSimple(RAB, KEN, 45, new TarifExpress()));
        return e;
    }

    static String dh(double montant) {
        return String.format(Locale.FRANCE, "%.2f DH", montant);
    }

    public static void main(String[] args) {
        List<String> tests = List.of("T1");
        List<String> aLancer = args.length == 0 ? tests : List.of(args[0].toUpperCase());
        for (String t : aLancer) {
            switch (t) {
                case "T1" -> t1();
                default -> System.out.println("Test inconnu : " + t);
            }
        }
    }

    static void t1() {
        System.out.println("=== T1 : Strategy (a) — politiques tarifaires remplaçables ===");
        Expedition e = figure1();
        double p = e.getColis().getPoids();
        System.out.println("Attendu : 15,20 DH + 19,40 DH = 34,60 DH");
        StringBuilder sb = new StringBuilder();
        for (Troncon t : e.getItineraire()) {
            System.out.println("  " + t + " : " + dh(t.calculerCout(p)));
            sb.append(sb.length() == 0 ? "" : " + ").append(dh(t.calculerCout(p)));
        }
        System.out.println("Obtenu  : " + sb + " = " + dh(e.estimerCout()));

        // On remplace la politique du tronçon 2, sans toucher à TronconSimple
        Troncon t2 = e.getItineraire().get(1);
        t2.setPolitique(new TarifStandard());
        System.out.println("Après setPolitique(TarifStandard) sur le tronçon 2");
        System.out.println("Attendu : tronçon 2 = 11,60 DH, total = 26,80 DH");
        System.out.println("Obtenu  : tronçon 2 = " + dh(t2.calculerCout(p)) + ", total = " + dh(e.estimerCout()));
    }
}
