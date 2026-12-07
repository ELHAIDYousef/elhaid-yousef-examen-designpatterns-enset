package ma.enset.security;

/**
 *
 * @author Yousef ELHAID
 */
public class SecurityContext {

    private static String utilisateur;
    private static String role;

    public static void connecter(String utilisateur, String role) {
        SecurityContext.utilisateur = utilisateur;
        SecurityContext.role = role;
    }

    public static void deconnecter() {
        utilisateur = null;
        role = null;
    }

    public static String getUtilisateur() {
        return utilisateur;
    }

    public static String getRole() {
        return role;
    }
}
