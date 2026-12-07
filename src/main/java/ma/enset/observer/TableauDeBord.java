package ma.enset.observer;

import ma.enset.model.Expedition;

/**
 *
 * @author Yousef ELHAID
 */
public class TableauDeBord implements ObservateurExpedition {

    @Override
    public void mettreAJour(Expedition e) {
        System.out.println("[Tableau de bord] Colis " + e.getColis().getReference()
                + " : nouvel état = " + e.getEtat().getNom());
    }
}
