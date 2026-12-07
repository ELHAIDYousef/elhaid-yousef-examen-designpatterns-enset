package ma.enset.observer;

import ma.enset.model.Expedition;

/**
 *
 * @author Yousef ELHAID
 */
public class ServiceInformationClient implements ObservateurExpedition {

    @Override
    public void mettreAJour(Expedition e) {
        System.out.println("[Service client] Message au client : votre colis "
                + e.getColis().getReference() + " est maintenant « " + e.getEtat().getNom() + " »");
    }
}
