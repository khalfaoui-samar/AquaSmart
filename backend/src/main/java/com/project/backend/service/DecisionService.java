package com.project.backend.service;

import com.project.backend.entites.*;
import com.project.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Service
public class DecisionService {

    @Autowired
    private SystemeArrosageRepository systemeArrosageRepository;

    @Autowired
    private CultureRepository cultureRepository;

    @Autowired
    private SystemeArrosageStateRepository systemeArrosageStateRepository;

    @Autowired
    private DonneesMeteoRepository donneesMeteoRepository;

    @Autowired
    private ModuleDecisionRepository moduleDecisionRepository;

    @Autowired
    private HistoriqueArrosageRepository historiqueArrosageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // Maps pour suivre si l'alerte a déjà été envoyée pour éviter le spam
    private java.util.Map<Long, Long> dernierEnvoiAlerteHumidite = new java.util.HashMap<>();
    private java.util.Map<Long, Long> dernierEnvoiAlerteEau = new java.util.HashMap<>();
    
    private static final long DELAI_ALERTE_MS = 3600000; // 1 heure pour l'humidité
    private static final long DELAI_ALERTE_EAU_MS = 21600000; // 6 heures pour le réservoir d'eau

    // ================================================================
    // DTO pour le résultat de décision
    // ================================================================
    public static class DecisionResult {
        public boolean arrosageDeclenche;
        public String decision;
        public String raison;
        public float humiditeActuelle;
        public float seuilDeclenchement;
        public float volumeEau;
        public boolean pluiePrevue;
        public String typeSol;
        public float multiplicateurSol;

        public DecisionResult(boolean arrosageDeclenche, String decision, String raison) {
            this.arrosageDeclenche = arrosageDeclenche;
            this.decision = decision;
            this.raison = raison;
        }
    }

    // ================================================================
    // MÉTHODE CENTRALE : Prendre une décision d'irrigation
    // ================================================================
    @Transactional
    public DecisionResult prendreDecision(Long systemeArrosageId, Long userId) {
        // 1. RÉCUPÉRER LE SYSTÈME D'ARROSAGE
        SystemeArrosage systeme = systemeArrosageRepository.findById(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé"));

        // VÉRIFIER LE NIVEAU D'EAU (Indépendant du mode AUTO/MANUEL)
        verifierEtEnvoyerAlerteReservoir(systeme, userId);

        // Vérifier que le système est en mode AUTO
        if (!"AUTO".equals(systeme.getModeActif())) {
            // LOGIQUE ALERTE MODE MANUEL
            verifierEtEnvoyerAlerteManuelle(systeme, userId);
            return new DecisionResult(false, "MODE_MANUEL", "Le système est en mode manuel");
        }

        // 2. RÉCUPÉRER LA CULTURE
        Culture culture = systeme.getCulture();
        if (culture == null) {
            return new DecisionResult(false, "PAS_DE_CULTURE", "Aucune culture configurée");
        }

        // 3. RÉCUPÉRER LE TYPE DE SOL (Retiré - multiplicateur par défaut)
        float multiplicateurSol = 1.0f;

        // 4. RÉCUPÉRER LA DERNIÈRE MESURE DEPUIS L'ÉTAT DU SYSTÈME
        SystemeArrosageState systemState = systemeArrosageStateRepository.findByDeviceId("default")
                .orElseGet(() -> systemeArrosageStateRepository.save(new SystemeArrosageState("default")));

        float humiditeActuelle = systemState.getTauxHumidite() != null ? systemState.getTauxHumidite().floatValue() : 0.0f;
        float seuilMin = culture.getSeuilHumiditeMin();

        // 5. RÉCUPÉRER LES DONNÉES MÉTÉO
        DonneesMeteo meteo = donneesMeteoRepository.findFirstByOrderByDatePrevisionDesc();
        boolean pluiePrevue = meteo != null && meteo.isPluiePrevue();

        // ================================================================
        // LOGIQUE DE DÉCISION
        // ================================================================

        DecisionResult result = new DecisionResult(false, "ATTENDRE", "Conditions normales");
        result.humiditeActuelle = humiditeActuelle;
        result.seuilDeclenchement = seuilMin;
        result.pluiePrevue = pluiePrevue;
        result.typeSol = "inconnu";
        result.multiplicateurSol = multiplicateurSol;

        // CRITÈRE 1 : Humidité sous le seuil minimum
        boolean humiditeInsuffisante = humiditeActuelle < seuilMin;

        // CRITÈRE 2 : Pas de pluie prévue
        boolean peutIrriguer = !pluiePrevue;

        // CRITÈRE 3 : Ajuster selon le type de sol (toujours vrai après suppression)
        boolean solNecessiteArrosage = true;

        // ================================================================
        // PRISE DE DÉCISION FINALE
        // ================================================================

        float levelEau = systemState.getNiveauEau() != null ? systemState.getNiveauEau().floatValue() : 100.0f;

        if (humiditeInsuffisante && peutIrriguer && solNecessiteArrosage) {
            // Check water level first
            if (levelEau < 20.0f) {
                result.arrosageDeclenche = false;
                result.decision = "NE_PAS_ARROSER";
                result.raison = String.format("Niveau d'eau du réservoir insuffisant (%.1f%% < 20%%)", levelEau);

                // Send email
                String nomPlante = culture != null ? culture.getTypeCulture() : "plante";
                try {
                    for (User user : getTargetUsers(userId)) {
                        emailService.sendLowWaterLevelNoWateringEmail(user.getEmail(), nomPlante);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to send low water level email: " + e.getMessage());
                }

                // Enregistrer l'échec dans l'historique
                HistoriqueArrosage historique = new HistoriqueArrosage(systeme, new Date(), 0, 0, "ECHOUE");
                if (userId != null) {
                    userRepository.findById(userId).ifPresent(historique::setUser);
                }
                historiqueArrosageRepository.save(historique);

                creerDiagnostic(systeme, culture, result, userId);
                return result;
            }

            // DÉCISION : ARROSER
            result.arrosageDeclenche = true;
            result.decision = "ARROSER";
            result.raison = String.format(
                "Humidité %.1f%% < seuil %.1f%%, pas de pluie prévue, sol: %s",
                humiditeActuelle, seuilMin, result.typeSol
            );

            // Calculer le volume d'eau
            float volumeBase = culture.getBesoinEau(); // L/m²/jour
            result.volumeEau = volumeBase * multiplicateurSol;

            // EXÉCUTER LES ACTIONS
            executerArrosage(systeme, culture, result, userId);

        } else if (!humiditeInsuffisante) {
            // Humidité suffisante
            result.decision = "HUMIDITE_SUFFISANTE";
            result.raison = String.format("Humidité actuelle %.1f%% >= seuil %.1f%%", humiditeActuelle, seuilMin);

        } else if (pluiePrevue) {
            // Pluie prévue
            result.decision = "ATTENDRE_PLUIE";
            result.raison = "Pluie prévue dans les prochaines heures";

        } else {
            // Attente (sol retient bien l'eau)
            result.decision = "ATTENDRE_SOL";
        }

        // Créer le ModuleDecision (log de diagnostic) dans tous les cas
        creerDiagnostic(systeme, culture, result, userId);

        return result;
    }

    // ================================================================
    // EXÉCUTION DE L'ARROSAGE
    // ================================================================
    @Transactional
    private void executerArrosage(SystemeArrosage systeme, Culture culture, DecisionResult result, Long userId) {
        // 1. Activer la pompe
        systeme.setPompeActive(true);
        systemeArrosageRepository.save(systeme);

        // 2. Créer l'historique d'arrosage
        HistoriqueArrosage historique = new HistoriqueArrosage();
        historique.setSystemeArrosage(systeme);
        historique.setDateArrosage(new Date());
        historique.setDuree(culture.getDureeArrosage());
        historique.setVolume(result.volumeEau);
        if (userId != null) {
            userRepository.findById(userId).ifPresent(historique::setUser);
        }
        historiqueArrosageRepository.save(historique);

        // 3. Envoyer notification si userId fourni
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setMessage(String.format(
                    "Arrosage automatique déclenché pour %s. Volume: %.1fL, Humidité: %.1f%%",
                    culture.getTypeCulture(), result.volumeEau, result.humiditeActuelle
                ));
                notification.setType("ARROSAGE_AUTO");
                notification.setLu(false);
                notification.setDateEnvoi(new Date());
                notificationRepository.save(notification);
            }
        }

        // 4. Planifier l'arrêt de la pompe (dans une vraie app, utiliser un scheduler)
        // Pour l'instant, on laisse la pompe active - à gérer via un job séparé
    }

    // ================================================================
    // CRÉATION DU DIAGNOSTIC
    // ================================================================
    @Transactional
    private void creerDiagnostic(SystemeArrosage systeme, Culture culture, DecisionResult result, Long userId) {
        ModuleDecision diagnostic = new ModuleDecision();
        diagnostic.setSystemeArrosage(systeme);
        diagnostic.setCulture(culture);
        diagnostic.setDecision(result.decision);
        diagnostic.setObservation(result.raison);

        // Créer un rapport JSON détaillé
        String rapportJson = String.format(
            "{\"humidite\":%.1f,\"seuil\":%.1f,\"pluiePrevue\":%b,\"typeSol\":\"%s\",\"multiplicateur\":%.2f,\"volume\":%.2f,\"arrosageDeclenche\":%b}",
            result.humiditeActuelle,
            result.seuilDeclenchement,
            result.pluiePrevue,
            result.typeSol != null ? result.typeSol : "inconnu",
            result.multiplicateurSol,
            result.volumeEau,
            result.arrosageDeclenche
        );
        diagnostic.setRapport(rapportJson);

        moduleDecisionRepository.save(diagnostic);
    }

    // ================================================================
    // MÉTHODES UTILITAIRES
    // ================================================================

    /**
     * Vérifier et exécuter la décision pour tous les systèmes en mode AUTO
     */
    public void verifierTousLesSystemes(Long userId) {
        var systemes = systemeArrosageRepository.findByModeActif("AUTO");
        for (SystemeArrosage systeme : systemes) {
            try {
                prendreDecision(systeme.getId(), userId);
            } catch (Exception e) {
                // Logger l'erreur mais continuer avec les autres systèmes
                System.err.println("Erreur pour système " + systeme.getId() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Arrêter la pompe après la durée d'arrosage
     */
    @Transactional
    public void arreterPompe(Long systemeArrosageId) {
        SystemeArrosage systeme = systemeArrosageRepository.findById(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système non trouvé"));

        systeme.setPompeActive(false);
        systemeArrosageRepository.save(systeme);

        // Notification d'arrêt
        if (systeme.getCulture() != null) {
            // Créer notification si nécessaire
        }
    }

    /**
     * Forcer un arrosage manuel (bypass la décision automatique)
     */
    @Transactional
    public DecisionResult forcerArrosage(Long systemeArrosageId, Long userId, String raison) {
        SystemeArrosage systeme = systemeArrosageRepository.findById(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système non trouvé"));

        Culture culture = systeme.getCulture();
        if (culture == null) {
            throw new RuntimeException("Aucune culture configurée");
        }

        float multiplicateur = 1.0f;
        float volume = culture.getBesoinEau() * multiplicateur;

        DecisionResult result = new DecisionResult(true, "ARROSAGE_FORCE", raison);
        result.volumeEau = volume;
        result.typeSol = "inconnu";

        // Exécuter l'arrosage
        executerArrosage(systeme, culture, result, userId);

        // Créer le diagnostic
        creerDiagnostic(systeme, culture, result, userId);

        return result;
    }

    /**
     * Obtenir l'état actuel pour monitoring
     */
    public DecisionResult getEtatSysteme(Long systemeArrosageId) {
        SystemeArrosage systeme = systemeArrosageRepository.findById(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système non trouvé"));

        Culture culture = systeme.getCulture();
        SystemeArrosageState systemState = systemeArrosageStateRepository.findByDeviceId("default")
                .orElseGet(() -> systemeArrosageStateRepository.save(new SystemeArrosageState("default")));
        DonneesMeteo meteo = donneesMeteoRepository.findFirstByOrderByDatePrevisionDesc();

        DecisionResult etat = new DecisionResult(false, "ETAT", "État actuel du système");
        etat.humiditeActuelle = systemState.getTauxHumidite() != null ? systemState.getTauxHumidite().floatValue() : 0;
        etat.seuilDeclenchement = culture != null ? culture.getSeuilHumiditeMin() : 0;
        etat.pluiePrevue = meteo != null && meteo.isPluiePrevue();
        etat.typeSol = "inconnu";

        return etat;
    }

    /**
     * Vérifier l'humidité en mode manuel et envoyer un email si nécessaire
     */
    private void verifierEtEnvoyerAlerteManuelle(SystemeArrosage systeme, Long userId) {
        if (userId == null) return;

        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getEmail() == null) return;

        SystemeArrosageState systemState = systemeArrosageStateRepository.findByDeviceId("default").orElse(null);
        if (systemState == null || systemState.getTauxHumidite() == null) return;

        Culture culture = systeme.getCulture();
        float seuilMin = culture != null ? culture.getSeuilHumiditeMin() : 40.0f;
        float humiditeActuelle = systemState.getTauxHumidite().floatValue();

        if (humiditeActuelle < seuilMin) {
            long maintenant = System.currentTimeMillis();
            Long dernierEnvoi = dernierEnvoiAlerteHumidite.get(systeme.getId());

            // Anti-spam : Envoyer une alerte seulement toutes les 1 heure maximum
            if (dernierEnvoi == null || (maintenant - dernierEnvoi) > DELAI_ALERTE_MS) {
                String nomPlante = culture != null ? culture.getTypeCulture() : "plante";
                String message = String.format("L’humidité du sol de votre %s est faible (%.1f%%). Veuillez arroser manuellement.", 
                                              nomPlante, humiditeActuelle);
                
                // 1. Envoyer l'email
                emailService.sendDrySoilAlert(user.getEmail(), nomPlante, (int) humiditeActuelle);
                
                // 2. Enregistrer dans la table Notification
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setMessage(message);
                notification.setType("ALERTE_HUMIDITE");
                notification.setLu(false);
                notification.setDateEnvoi(new Date());
                notificationRepository.save(notification);

                dernierEnvoiAlerteHumidite.put(systeme.getId(), maintenant);
                System.out.println("📧 Alerte humidité envoyée et enregistrée pour " + nomPlante);
            }
        }
    }

    /**
     * Vérifier le niveau du réservoir et envoyer un email si nécessaire
     */
    private void verifierEtEnvoyerAlerteReservoir(SystemeArrosage systeme, Long userId) {
        if (userId == null) return;

        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getEmail() == null) return;

        SystemeArrosageState systemState = systemeArrosageStateRepository.findByDeviceId("default").orElse(null);
        if (systemState == null || systemState.getNiveauEau() == null) return;

        float niveauEau = systemState.getNiveauEau().floatValue(); // En pourcentage (0-100)
        float seuilAlerte = 20.0f; // Alerte si moins de 20%

        if (niveauEau < seuilAlerte) {
            long maintenant = System.currentTimeMillis();
            Long dernierEnvoi = dernierEnvoiAlerteEau.get(systeme.getId());

            // Anti-spam : Envoyer une alerte seulement toutes les 6 heures maximum
            if (dernierEnvoi == null || (maintenant - dernierEnvoi) > DELAI_ALERTE_EAU_MS) {
                String message = "Le niveau d'eau du réservoir est critique. Veuillez le remplir pour protéger la pompe.";
                
                // 1. Envoyer l'email
                emailService.sendWaterLevelAlert(user.getEmail());
                
                // 2. Enregistrer dans la table Notification
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setMessage(message);
                notification.setType("ALERTE_RESERVOIR");
                notification.setLu(false);
                notification.setDateEnvoi(new Date());
                notificationRepository.save(notification);

                dernierEnvoiAlerteEau.put(systeme.getId(), maintenant);
                System.out.println("📧 Alerte réservoir vide envoyée et enregistrée");
            }
        }
    }

    private List<User> getTargetUsers(Long userId) {
        List<User> targetUsers = new ArrayList<>();
        if (userId != null) {
            userRepository.findById(userId).ifPresent(targetUsers::add);
        }
        if (targetUsers.isEmpty()) {
            targetUsers.addAll(userRepository.findAll());
        }
        return targetUsers;
    }
}
