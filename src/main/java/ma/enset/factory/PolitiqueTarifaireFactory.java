package ma.enset.factory;

import ma.enset.adapter.AncienCalculateurAdapter;
import ma.enset.legacy.AncienCalculateur;
import ma.enset.strategy.PolitiqueTarifaire;
import ma.enset.strategy.TarifExpress;
import ma.enset.strategy.TarifStandard;

/**
 *
 * @author Yousef ELHAID
 */
public class PolitiqueTarifaireFactory {

    // Un seul endroit pour créer les politiques tarifaires
    public static PolitiqueTarifaire creer(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Type de tarif inconnu : null");
        }
        return switch (type) {
            case "STANDARD" -> new TarifStandard();
            case "EXPRESS" -> new TarifExpress();
            case "ANCIEN" -> new AncienCalculateurAdapter(new AncienCalculateur());
            default -> throw new IllegalArgumentException("Type de tarif inconnu : " + type);
        };
    }
}
