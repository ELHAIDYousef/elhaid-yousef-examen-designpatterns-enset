package ma.enset.builder;

import java.util.ArrayList;
import java.util.List;
import ma.enset.factory.PolitiqueTarifaireFactory;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TronconSimple;

/**
 *
 * @author Yousef ELHAID
 */
public class ExpeditionBuilder {

    private Colis colis;
    private final List<TronconSimple> troncons = new ArrayList<>();

    public ExpeditionBuilder colis(String reference, double poids) {
        this.colis = new Colis(reference, poids);
        return this;
    }

    // typeTarif : "STANDARD", "EXPRESS" ou "ANCIEN" (créé par la Factory)
    public ExpeditionBuilder troncon(Site depart, Site arrivee, double distance, String typeTarif) {
        troncons.add(new TronconSimple(depart, arrivee, distance, PolitiqueTarifaireFactory.creer(typeTarif)));
        return this;
    }

    public Expedition build() {
        if (colis == null) {
            throw new IllegalStateException("Construction impossible : colis manquant");
        }
        Expedition e = new Expedition(colis);
        for (TronconSimple t : troncons) {
            e.ajouterTroncon(t);
        }
        return e;
    }
}
