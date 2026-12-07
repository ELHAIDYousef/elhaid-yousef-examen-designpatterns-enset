package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

/**
 *
 * @author Yousef ELHAID
 */
@Aspect
// Journalisation à l'extérieur de la sécurité : un refus est journalisé comme exception
@DeclarePrecedence("ma.enset.aspects.LoggingAspect, ma.enset.aspects.SecurityAspect")
public class LoggingAspect {

    // Niveau d'appel courant : 2 espaces d'indentation par niveau
    private static int profondeur = 0;

    // Getters, toString() et méthodes générées des enums exclus pour garder des logs lisibles
    @Around("execution(* *(..)) && (within(ma.enset.model..*) || within(ma.enset.strategy..*) || within(ma.enset.legacy..*)"
            + " || within(ma.enset.adapter..*) || within(ma.enset.state..*) || within(ma.enset.observer..*) || within(ma.enset.decorator..*)"
            + " || within(ma.enset.factory..*) || within(ma.enset.builder..*))"
            + " && !execution(* get*()) && !execution(String toString())"
            + " && !execution(* values()) && !execution(* valueOf(..))")
    public Object journaliser(ProceedingJoinPoint jp) throws Throwable {
        String methode = jp.getSignature().getDeclaringType().getSimpleName()
                + "." + jp.getSignature().getName() + "()";
        String marge = "  ".repeat(profondeur);
        System.out.println("[LOG] " + marge + "→ " + methode);
        profondeur++;
        try {
            Object resultat = jp.proceed();
            profondeur--;
            System.out.println("[LOG] " + marge + "← " + methode + " : succès");
            return resultat;
        } catch (Throwable t) {
            profondeur--;
            System.out.println("[LOG] " + marge + "← " + methode + " : exception "
                    + t.getClass().getSimpleName() + " (" + t.getMessage() + ")");
            throw t; // l'exception est toujours relancée
        }
    }
}
