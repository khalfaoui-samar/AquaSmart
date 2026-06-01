package com.project.backend.service;

import com.project.backend.entites.*;
import com.project.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PlanningExecutionService {

    @Autowired
    private PlanArrosageAccepteRepository planRepository;

    @Autowired
    private SystemeArrosageRepository systemeRepository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private HistoriqueArrosageRepository historiqueArrosageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    /**
     * Vérifie chaque minute s'il y a des arrosages planifiés à exécuter
     */
    @Scheduled(cron = "0 */1 * * * *")
    @Transactional
    public void checkAndExecutePlannings() {
        LocalDateTime now = LocalDateTime.now();
        List<PlanArrosageAccepte> duePlans = planRepository.findByActifTrueAndProchainArrosageBefore(now);

        for (PlanArrosageAccepte plan : duePlans) {
            executePlan(plan);
        }
    }

    private void executePlan(PlanArrosageAccepte plan) {
        try {
            User user = plan.getUser();
            Plante plante = plan.getPlante();
            Culture culture = plan.getCulture();

            // Trouver le système d'arrosage (on prend le premier par défaut ou celui lié à la culture)
            // Dans ce projet, il semble y avoir un système par défaut
            Optional<SystemeArrosage> systemeOpt = systemeRepository.findAll().stream().findFirst();
            
            if (systemeOpt.isEmpty()) {
                System.err.println("Aucun système d'arrosage trouvé pour exécuter le plan de " + plante.getNom());
                return;
            }

            SystemeArrosage systeme = systemeOpt.get();
            
            // Récupérer la dernière mesure depuis SensorData
            SensorData latestData = sensorDataRepository.findTopByOrderByTimestampDesc();
            
            if (latestData == null) {
                System.err.println("Aucune donnée capteur disponible dans SensorData");
                return;
            }

            float humiditeActuelle = latestData.getSoilMoisture().floatValue();
            float distance = latestData.getDistance();
            float seuilHumidite = culture.getSeuilHumiditeMin();

            // LOGIQUE DEMANDÉE :
            
            // 1. Si le niveau d'eau est trop faible (distance représente ici le niveau d'eau)
            if (distance < 20.0f) {
                emailService.sendLowWaterLevelNoWateringEmail(user.getEmail(), plante.getNom());
                System.out.println("Plan ignoré pour " + plante.getNom() + " : Niveau d'eau faible (" + distance + "%)");
                
                // Enregistrer l'échec dans l'historique
                HistoriqueArrosage historique = new HistoriqueArrosage(systeme, new java.util.Date(), 0, 0, "ECHOUE");
                historiqueArrosageRepository.save(historique);
            } 
            // 2. Si le sol est déjà humide
            else if (humiditeActuelle > seuilHumidite) {
                emailService.sendSoilWetNoWateringEmail(user.getEmail(), plante.getNom(), (int) humiditeActuelle);
                System.out.println("Plan ignoré pour " + plante.getNom() + " : Sol déjà humide (" + humiditeActuelle + "%)");
                
                // Enregistrer l'annulation dans l'historique
                HistoriqueArrosage historique = new HistoriqueArrosage(systeme, new java.util.Date(), 0, 0, "ANNULE");
                historiqueArrosageRepository.save(historique);
            } 
            // 3. Sinon, on déclenche l'arrosage
            else {
                // Activer la pompe dans l'état (Real-time)
                systemeArrosageStateService.updatePumpState(true, "PLAN_" + plante.getNom());
                
                // Activer la pompe dans l'entité (Database)
                systeme.setPompeActive(true);
                systemeRepository.save(systeme);

                // Créer l'historique d'arrosage
                HistoriqueArrosage historique = new HistoriqueArrosage();
                historique.setSystemeArrosage(systeme);
                historique.setDateArrosage(new java.util.Date());
                historique.setDuree(plan.getDureeMinutes());
                historique.setVolume(plan.getQuantiteEau());
                historique.setStatut("TERMINE");
                historiqueArrosageRepository.save(historique);

                // Créer une notification interne
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setMessage("Arrosage planifié déclenché pour " + plante.getNom());
                notification.setType("PLANNING_AUTO");
                notification.setLu(false);
                notification.setDateEnvoi(new java.util.Date());
                notificationRepository.save(notification);

                // Envoyer l'email
                emailService.sendWateringTriggeredEmail(user.getEmail(), plante.getNom(), plan.getDureeMinutes());
                System.out.println("Arrosage déclenché pour " + plante.getNom() + " (Planifié)");
            }

            // Mettre à jour la date du prochain arrosage
            plan.calculerProchainArrosage();
            planRepository.save(plan);

        } catch (Exception e) {
            System.err.println("Erreur lors de l'exécution du plan " + plan.getId() + " : " + e.getMessage());
        }
    }
}
