package ma.enset.state;

/**
 *
 * @author Yousef ELHAID
 */
public class EtatLivree implements EtatExpedition {

    // Tout est refusé (comportement par défaut)
    @Override
    public String getNom() {
        return "Livrée";
    }
}
