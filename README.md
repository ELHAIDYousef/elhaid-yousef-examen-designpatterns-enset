# Expédition de colis — Examen Design Patterns (GLSID, ENSET 2026)

Système logistique en Java 21 (Maven) qui prépare et suit des expéditions de colis entre des sites.
Une `Expedition` concerne un `Colis` (référence, poids > 0 kg) et un itinéraire ordonné de `Troncon`
(deux `Site`, distance > 0 km, l'arrivée d'un tronçon est le départ du suivant).

Exemple fil rouge (Figure 1) : Casablanca (dépôt) → 90 km → Rabat (centre de tri) → 45 km → Kénitra (point relais).

## Conditions, patterns et classes

| Condition | Pattern | Classes |
|---|---|---|
| a. Politiques tarifaires remplaçables | Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress` |
| b. Ancien calculateur réutilisé | Adapter | `AncienCalculateur`, `AncienCalculateurAdapter` |
| c. Préparation → En transit → Livrée | State | `EtatExpedition`, `EtatPreparation`, `EtatEnTransit`, `EtatLivree` |
| d. Notifier à chaque changement d'état | Observer | `ObservateurExpedition`, `TableauDeBord`, `ServiceInformationClient` |
| e. Options cumulables sur un tronçon | Decorator | `OptionTroncon`, `SuiviRenforce` (+3 DH), `ManutentionSpeciale` (+7 DH) |
| f. Journaliser les méthodes du modèle | Aspect (AspectJ) | `LoggingAspect` |
| g. Seul le rôle AGENT expédie / confirme | Aspect (AspectJ) | `SecurityAspect`, `SecurityContext` |
| Amélioration : créer les tarifs au même endroit | Factory | `PolitiqueTarifaireFactory` |
| Amélioration : construire une expédition lisiblement | Builder | `ExpeditionBuilder` |

## Structure des packages

```
ma.enset
├── Application     tests T1…T12 (main)
├── model           TypeSite, Site, Colis, Troncon, TronconSimple, Expedition
├── strategy        PolitiqueTarifaire, TarifStandard, TarifExpress
├── legacy          AncienCalculateur
├── adapter         AncienCalculateurAdapter
├── state           EtatExpedition, EtatPreparation, EtatEnTransit, EtatLivree
├── observer        ObservateurExpedition, TableauDeBord, ServiceInformationClient
├── decorator       OptionTroncon, SuiviRenforce, ManutentionSpeciale
├── aspects         LoggingAspect, SecurityAspect
├── security        SecurityContext
├── factory         PolitiqueTarifaireFactory
└── builder         ExpeditionBuilder
```

## Diagramme des classes principales

```mermaid
classDiagram
    class Expedition {
        -Colis colis
        -List~Troncon~ itineraire
        -EtatExpedition etat
        -List~ObservateurExpedition~ observateurs
        +ajouterTroncon(Troncon)
        +expedier()
        +confirmerLivraison()
        +estimerCout() double
        +itineraireValide() boolean
        +abonner(ObservateurExpedition)
        +desabonner(ObservateurExpedition)
    }
    class Colis
    class Site
    class Troncon {
        <<interface>>
        +calculerCout(poids) double
        +setPolitique(PolitiqueTarifaire)
    }
    class TronconSimple
    class OptionTroncon {
        <<abstract>>
    }
    class SuiviRenforce
    class ManutentionSpeciale
    class PolitiqueTarifaire {
        <<interface>>
        +calculerCout(poids, distance) double
    }
    class TarifStandard
    class TarifExpress
    class AncienCalculateurAdapter
    class AncienCalculateur
    class EtatExpedition {
        <<interface>>
    }
    class ObservateurExpedition {
        <<interface>>
        +mettreAJour(Expedition)
    }

    Expedition --> Colis
    Expedition *-- Troncon
    Expedition --> EtatExpedition
    Expedition --> ObservateurExpedition
    Troncon <|.. TronconSimple
    Troncon <|.. OptionTroncon
    OptionTroncon <|-- SuiviRenforce
    OptionTroncon <|-- ManutentionSpeciale
    OptionTroncon o-- Troncon
    TronconSimple --> Site
    TronconSimple --> PolitiqueTarifaire
    PolitiqueTarifaire <|.. TarifStandard
    PolitiqueTarifaire <|.. TarifExpress
    PolitiqueTarifaire <|.. AncienCalculateurAdapter
    AncienCalculateurAdapter --> AncienCalculateur
    EtatExpedition <|.. EtatPreparation
    EtatExpedition <|.. EtatEnTransit
    EtatExpedition <|.. EtatLivree
    ObservateurExpedition <|.. TableauDeBord
    ObservateurExpedition <|.. ServiceInformationClient
```

## Lancer

Toujours avec **Maven** : le tissage AspectJ se fait à la compilation (`aspectj-maven-plugin`).
Le bouton Run d'IntelliJ compile avec `javac` et ne tisse pas les aspects, sauf si
« Delegate IDE build/run actions to Maven » est activé.

```bash
mvn clean compile                           # affiche les lignes de tissage (advised by around advice)
mvn -q compile exec:java                    # tous les tests
mvn -q compile exec:java -Dexec.args="T1"   # un seul test
```

## Tests

Pas de JUnit : ce sont des scénarios dans `Application`, une méthode par test.
Chaque test affiche son titre, l'attendu, l'obtenu et, pour les refus, l'état.

| Test | Contenu | Résultat attendu |
|---|---|---|
| T1 | Strategy : remplacer la politique du tronçon 2 | `15,20 + 19,40 = 34,60 DH`, puis `11,60` et `26,80 DH` |
| T2 | Adapter : 2,3456 kg → 2346 g | `15,50 DH` |
| T3 | Validations : poids 0, distance négative, itinéraire vide ou non continu | refus, état = Préparation |
| T4 | State : cycle normal | Préparation → En transit → Livrée |
| T5 | State : appels refusés | refus, état inchangé |
| T6 | Observer : abonnement / désabonnement | 2 notifications, puis 1, puis 0 (refus) |
| T7 | Decorator : options cumulées | `25,20 + 22,40 = 47,60 DH`, puis `57,20 DH` |
| T8 | Journalisation | logs `succès` et `exception IllegalStateException` |
| T9 | Sécurité : rôle AGENT | En transit, puis Livrée |
| T10 | Sécurité : accès refusé | `SecurityException`, état inchangé |
| T11 | Factory : `STANDARD`, `EXPRESS`, `ANCIEN`, `AVION` | `15,20`, `24,80`, `15,50 DH` ; `AVION` refusé |
| T12 | Builder : Figure 1 reconstruite | `34,60 DH` ; `build()` sans colis refusé |
