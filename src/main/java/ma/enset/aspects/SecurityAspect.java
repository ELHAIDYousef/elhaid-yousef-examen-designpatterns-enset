package ma.enset.aspects;

import ma.enset.security.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 *
 * @author Yousef ELHAID
 */
@Aspect
public class SecurityAspect {

    @Around("execution(void ma.enset.model.Expedition.expedier()) || execution(void ma.enset.model.Expedition.confirmerLivraison())")
    public Object verifierRole(ProceedingJoinPoint jp) throws Throwable {
        if (!"AGENT".equals(SecurityContext.getRole())) {
            String methode = jp.getSignature().getName();
            // Refus : proceed() n'est pas appelé, donc aucun changement d'état
            throw new SecurityException("Accès refusé : " + methode + "() exige le rôle AGENT (utilisateur = "
                    + SecurityContext.getUtilisateur() + ", rôle = " + SecurityContext.getRole() + ")");
        }
        return jp.proceed();
    }
}
