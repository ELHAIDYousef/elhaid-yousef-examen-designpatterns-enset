package ma.enset.model;

/**
 *
 * @author Yousef ELHAID
 */
public class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    @Override
    public String toString() {
        return nom + " (" + type + ")";
    }
}
