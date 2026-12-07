package ma.enset;

import java.util.Locale;
import ma.enset.adapter.AncienCalculateurAdapter;
import ma.enset.builder.ExpeditionBuilder;
import ma.enset.decorator.ManutentionSpeciale;
import ma.enset.decorator.SuiviRenforce;
import ma.enset.factory.PolitiqueTarifaireFactory;
import ma.enset.legacy.AncienCalculateur;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.Troncon;
import ma.enset.model.TronconSimple;
import ma.enset.model.TypeSite;
import ma.enset.observer.ServiceInformationClient;
import ma.enset.observer.TableauDeBord;
import ma.enset.security.SecurityContext;
import ma.enset.strategy.PolitiqueTarifaire;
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
        // Sans argument : tous les tests. Avec un argument (ex. T3) : seulement ce test.
        String test = args.length > 0 ? args[0].toUpperCase() : "TOUS";

        switch (test) {
            case "T1"  -> t1();
            case "T2"  -> t2();
            case "T3"  -> t3();
            case "T4"  -> t4();
            case "T5"  -> t5();
            case "T6"  -> t6();
            case "T7"  -> t7();
            case "T8"  -> t8();
            case "T9"  -> t9();
            case "T10" -> t10();
            case "T11" -> t11();
            case "T12" -> t12();
            default    -> {
                t1(); t2(); t3(); t4(); t5();
                t6(); t7(); t8(); t9(); t10(); t11(); t12();
            }
        }
    }

    static void t1() {
        SecurityContext.connecter("agent1", "AGENT");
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

    static void t2() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T2 : Adapter (b) — ancien calculateur ===");
        Expedition e = new Expedition(new Colis("COL-002", 2.3456));
        e.ajouterTroncon(new TronconSimple(CAS, RAB, 90, new AncienCalculateurAdapter(new AncienCalculateur())));
        System.out.println("Attendu : 2346 g, 90.0 km, 1550 centimes -> 15,50 DH");
        double cout = e.estimerCout();
        System.out.println("Obtenu  : " + dh(cout));
    }

    // Exécute une action qui doit être refusée ; affiche le message et l'état
    static void attendreRefus(String libelle, Runnable action, Expedition e) {
        System.out.println("Attendu : refus" + (e == null ? "" : ", état = " + e.getEtat().getNom()));
        try {
            action.run();
            System.out.println("Obtenu  : ACCEPTÉ (anormal) — " + libelle);
        } catch (RuntimeException ex) {
            System.out.println("Obtenu  : refus -> " + ex.getMessage());
        }
        if (e != null) {
            System.out.println("État    : " + e.getEtat().getNom());
        }
    }

    static void t3() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T3 : Validations et itinéraire invalide ===");
        System.out.println("-- 1. Colis de poids 0");
        attendreRefus("colis", () -> new Colis("COL-X", 0), null);

        System.out.println("-- 2. Tronçon de distance -10");
        attendreRefus("tronçon", () -> new TronconSimple(CAS, RAB, -10, new TarifStandard()), null);

        System.out.println("-- 3. Itinéraire vide : estimerCout()");
        Expedition vide = new Expedition(new Colis("COL-003", 1.0));
        attendreRefus("estimerCout", vide::estimerCout, vide);
        System.out.println("-- 3. Itinéraire vide : expedier()");
        attendreRefus("expedier", vide::expedier, vide);

        System.out.println("-- 4. Itinéraire non continu (CAS->RAB puis KEN->RAB)");
        Expedition rompu = new Expedition(new Colis("COL-004", 1.0));
        rompu.ajouterTroncon(new TronconSimple(CAS, RAB, 90, new TarifStandard()));
        rompu.ajouterTroncon(new TronconSimple(KEN, RAB, 45, new TarifStandard()));
        System.out.println("itineraireValide() = " + rompu.itineraireValide() + " (attendu : false)");
        attendreRefus("estimerCout", rompu::estimerCout, rompu);
        attendreRefus("expedier", rompu::expedier, rompu);
    }

    static void t4() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T4 : State (c) — cycle normal ===");
        Expedition e = figure1();
        System.out.println("Attendu : Préparation -> En transit -> Livrée");
        System.out.println("État initial          : " + e.getEtat().getNom());
        e.expedier();
        System.out.println("Après expedier()      : " + e.getEtat().getNom());
        e.confirmerLivraison();
        System.out.println("Après confirmerLivraison() : " + e.getEtat().getNom());
    }

    static void t5() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T5 : State (c) — appels refusés ===");
        Expedition e = figure1();
        System.out.println("-- 1. confirmerLivraison() en Préparation");
        attendreRefus("confirmerLivraison", e::confirmerLivraison, e);

        e.expedier();
        System.out.println("-- 2. ajouterTroncon() en transit");
        attendreRefus("ajouterTroncon", () -> e.ajouterTroncon(new TronconSimple(KEN, CAS, 100, new TarifStandard())), e);
        System.out.println("Tronçons : " + e.getItineraire().size() + " (attendu : 2)");

        e.confirmerLivraison();
        System.out.println("-- 3. expedier() une fois Livrée");
        attendreRefus("expedier", e::expedier, e);
    }

    static void t6() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T6 : Observer (d) — abonnement et désabonnement ===");
        Expedition e = figure1();
        TableauDeBord tableau = new TableauDeBord();
        ServiceInformationClient service = new ServiceInformationClient();
        e.abonner(tableau);
        e.abonner(service);

        System.out.println("-- 1. Deux abonnés, expedier()");
        System.out.println("Attendu : 2 notifications");
        e.expedier();

        System.out.println("-- 2. Service client désabonné, confirmerLivraison()");
        e.desabonner(service);
        System.out.println("Attendu : 1 notification (tableau de bord)");
        e.confirmerLivraison();

        System.out.println("-- 3. expedier() sur une expédition Livrée");
        System.out.println("Attendu : refus, aucune notification");
        try {
            e.expedier();
            System.out.println("Obtenu  : ACCEPTÉ (anormal)");
        } catch (IllegalStateException ex) {
            System.out.println("Obtenu  : refus -> " + ex.getMessage() + " (aucune notification)");
        }
        System.out.println("État    : " + e.getEtat().getNom());
    }

    static void t7() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T7 : Decorator (e) — options cumulables ===");
        Expedition e = new Expedition(new Colis("COL-001", 2.0));
        Troncon t1 = new ManutentionSpeciale(new SuiviRenforce(new TronconSimple(CAS, RAB, 90, new TarifStandard())));
        Troncon t2 = new SuiviRenforce(new TronconSimple(RAB, KEN, 45, new TarifExpress()));
        e.ajouterTroncon(t1);
        e.ajouterTroncon(t2);
        double p = e.getColis().getPoids();
        System.out.println("Attendu : 25,20 DH + 22,40 DH = 47,60 DH");
        System.out.println("  " + t1);
        System.out.println("  " + t2);
        System.out.println("Obtenu  : " + dh(t1.calculerCout(p)) + " + " + dh(t2.calculerCout(p))
                + " = " + dh(e.estimerCout()));

        // La politique change sur le tronçon décoré : les options restent
        t1.setPolitique(new TarifExpress());
        System.out.println("Après setPolitique(TarifExpress) sur le tronçon 1 décoré");
        System.out.println("Attendu : tronçon 1 = 34,80 DH, total = 57,20 DH");
        System.out.println("Obtenu  : tronçon 1 = " + dh(t1.calculerCout(p)) + ", total = " + dh(e.estimerCout()));
    }

    static void t8() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T8 : Journalisation (f) — succès et exception ===");
        Expedition e = figure1();
        System.out.println("-- 1. estimerCout()");
        System.out.println("Attendu : logs avec succès");
        double cout = e.estimerCout();
        System.out.println("Obtenu  : " + dh(cout));

        System.out.println("-- 2. confirmerLivraison() en Préparation");
        System.out.println("Attendu : logs avec exception IllegalStateException");
        try {
            e.confirmerLivraison();
            System.out.println("Obtenu  : ACCEPTÉ (anormal)");
        } catch (IllegalStateException ex) {
            System.out.println("Obtenu  : refus -> " + ex.getMessage());
        }
        System.out.println("État    : " + e.getEtat().getNom());
    }

    static void t9() {
        System.out.println("=== T9 : Sécurité (g) — rôle AGENT accepté ===");
        SecurityContext.connecter("agent1", "AGENT");
        Expedition e = figure1();
        System.out.println("Attendu : En transit, puis Livrée");
        e.expedier();
        System.out.println("Obtenu  : après expedier() -> " + e.getEtat().getNom());
        e.confirmerLivraison();
        System.out.println("Obtenu  : après confirmerLivraison() -> " + e.getEtat().getNom());
    }

    static void t10() {
        System.out.println("=== T10 : Sécurité (g) — accès refusé, état inchangé ===");
        Expedition e = figure1();

        System.out.println("-- 1. CLIENT : expedier()");
        SecurityContext.connecter("client1", "CLIENT");
        attendreRefus("expedier", e::expedier, e);

        System.out.println("-- 2. Déconnecté : expedier()");
        SecurityContext.deconnecter();
        attendreRefus("expedier", e::expedier, e);

        System.out.println("-- 3. AGENT : expedier() accepté, puis CLIENT : confirmerLivraison()");
        SecurityContext.connecter("agent1", "AGENT");
        e.expedier();
        System.out.println("Après expedier() par l'agent : " + e.getEtat().getNom());
        SecurityContext.connecter("client1", "CLIENT");
        attendreRefus("confirmerLivraison", e::confirmerLivraison, e);
    }

    static void t11() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T11 : Factory — création des politiques tarifaires ===");
        System.out.println("Tronçon CAS -> RAB 90 km, colis de 2 kg");
        System.out.println("Attendu : STANDARD = 15,20 DH, EXPRESS = 24,80 DH, ANCIEN = 15,50 DH");
        StringBuilder sb = new StringBuilder();
        for (String type : new String[]{"STANDARD", "EXPRESS", "ANCIEN"}) {
            PolitiqueTarifaire politique = PolitiqueTarifaireFactory.creer(type);
            Troncon t = new TronconSimple(CAS, RAB, 90, politique);
            sb.append(sb.length() == 0 ? "" : ", ").append(type).append(" = ").append(dh(t.calculerCout(2.0)));
        }
        System.out.println("Obtenu  : " + sb);

        System.out.println("-- Type inconnu : AVION");
        attendreRefus("creer", () -> PolitiqueTarifaireFactory.creer("AVION"), null);
    }

    static void t12() {
        SecurityContext.connecter("agent1", "AGENT");
        System.out.println("=== T12 : Builder — construction de la Figure 1 ===");
        Expedition e = new ExpeditionBuilder()
                .colis("COL-001", 2.0)
                .troncon(CAS, RAB, 90, "STANDARD")
                .troncon(RAB, KEN, 45, "EXPRESS")
                .build();
        System.out.println("Colis : " + e.getColis());
        for (Troncon t : e.getItineraire()) {
            System.out.println("  " + t);
        }
        System.out.println("Attendu : itinéraire valide, coût = 34,60 DH");
        System.out.println("Obtenu  : valide = " + e.itineraireValide() + ", coût = " + dh(e.estimerCout()));

        System.out.println("-- build() sans colis");
        attendreRefus("build", () -> new ExpeditionBuilder().troncon(CAS, RAB, 90, "STANDARD").build(), null);
    }
}
