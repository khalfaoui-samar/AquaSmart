package com.project.backend.service;

import com.project.backend.entites.*;
import com.project.backend.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PlanningExecutionService {

    private static final Logger log = LoggerFactory.getLogger(PlanningExecutionService.class);

    @Autowired
    private PlanArrosageAccepteRepository planRepository;

    @Autowired
    private ManualWateringScheduleRepository manualWateringScheduleRepository;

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

        if (!duePlans.isEmpty()) {
            log.info("PlanningExecutionService: {} plan(s) automatique(s) à exécuter (now={})", duePlans.size(), now);
        } else {
            log.debug("PlanningExecutionService: aucun plan automatique à exécuter (now={})", now);
        }

        for (PlanArrosageAccepte plan : duePlans) {
            executePlan(plan);
        }
    }

    @Scheduled(cron = "*/10 * * * * *")
    @Transactional
    public void checkAndExecuteManualSchedules() {
        LocalDateTime now = LocalDateTime.now();

        List<ManualWateringSchedule> toStart = manualWateringScheduleRepository
                .findByStatusAndScheduledAtLessThanEqual(ManualWateringSchedule.Status.PENDING, now);
        for (ManualWateringSchedule schedule : toStart) {
            startManualSchedule(schedule, now);
        }

        List<ManualWateringSchedule> toStop = manualWateringScheduleRepository
                .findByStatusAndStopAtLessThanEqual(ManualWateringSchedule.Status.RUNNING, now);
        for (ManualWateringSchedule schedule : toStop) {
            stopManualSchedule(schedule, now);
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
                log.warn("Aucun système d'arrosage trouvé pour exécuter le plan {}", plan.getId());
                return;
            }

            SystemeArrosage systeme = systemeOpt.get();

            // Récupérer la dernière mesure depuis SensorData
            SensorData latestData = sensorDataRepository.findTopByOrderByTimestampDesc();

            if (latestData == null) {
                log.warn("Aucune donnée capteur disponible dans SensorData (planId={})", plan.getId());
                return;
            }

            float humiditeActuelle = latestData.getSoilMoisture().floatValue();
            float distance = latestData.getDistance();
            float seuilHumidite = culture.getSeuilHumiditeMin();

            // LOGIQUE DEMANDÉE :

            // 1. Si le niveau d'eau est trop faible (distance représente ici le niveau d'eau)
            if (distance < 20.0f) {
                emailService.sendLowWaterLevelNoWateringEmail(user.getEmail(), plante.getNom());
                log.info("Plan ignoré (niveau d'eau faible) (planId={}, plante={}, niveauEau={})", plan.getId(), plante.getNom(), distance);

                // Enregistrer l'échec dans l'historique
                HistoriqueArrosage historique = new HistoriqueArrosage(systeme, new java.util.Date(), 0, 0, "ECHOUE");
                historique.setUser(user);
                historiqueArrosageRepository.save(historique);
            }
            // 2. Si le sol est déjà humide
            else if (humiditeActuelle > seuilHumidite) {
                emailService.sendSoilWetNoWateringEmail(user.getEmail(), plante.getNom(), (int) humiditeActuelle);
                log.info("Plan ignoré (sol humide) (planId={}, plante={}, humiditeActuelle={}, seuilMin={})",
                        plan.getId(), plante.getNom(), humiditeActuelle, seuilHumidite);

                // Enregistrer l'annulation dans l'historique
                HistoriqueArrosage historique = new HistoriqueArrosage(systeme, new java.util.Date(), 0, 0, "ANNULE");
                historique.setUser(user);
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
                historique.setUser(user);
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
                log.info("Arrosage déclenché (planifié) (planId={}, plante={}, dureeMinutes={}, quantiteEau={})",
                        plan.getId(), plante.getNom(), plan.getDureeMinutes(), plan.getQuantiteEau());
            }

            // Mettre à jour la date du prochain arrosage
            plan.calculerProchainArrosage();
            planRepository.save(plan);

        } catch (Exception e) {
            log.error("Erreur lors de l'exécution du plan {}", plan.getId(), e);
        }
    }

    private void startManualSchedule(ManualWateringSchedule schedule, LocalDateTime now) {
        try {
            if (schedule.getDurationSeconds() == null || schedule.getDurationSeconds() <= 0) {
                schedule.setStatus(ManualWateringSchedule.Status.FAILED);
                schedule.setLastError("Durée invalide");
                schedule.setFinishedAt(now);
                manualWateringScheduleRepository.save(schedule);
                return;
            }

            // Retrieve latest readings
            SensorData latestData = sensorDataRepository.findTopByOrderByTimestampDesc();
            if (latestData != null) {
                float distance = latestData.getDistance();
                float humiditeActuelle = latestData.getSoilMoisture().floatValue();
                
                // Get the threshold for the plant or default
                float seuilHumidite = 50.0f; // Default threshold
                if (schedule.getPlante() != null) {
                    Culture culture = Culture.fromType(schedule.getPlante().getNom());
                    seuilHumidite = culture.getSeuilHumiditeMin();
                }

                User user = schedule.getUser();
                String email = user != null ? user.getEmail() : null;
                String nomPlante = schedule.getPlante() != null ? schedule.getPlante().getNom() : "plante";

                // Check water level
                if (distance < 20.0f) {
                    schedule.setStatus(ManualWateringSchedule.Status.FAILED);
                    schedule.setLastError("Niveau d'eau insuffisant (distance: " + distance + ")");
                    schedule.setFinishedAt(now);
                    manualWateringScheduleRepository.save(schedule);
                    
                    if (email != null) {
                        try {
                            emailService.sendLowWaterLevelNoWateringEmail(email, nomPlante);
                        } catch (Exception ex) {
                            log.error("Failed to send low water level email", ex);
                        }
                    }
                    return;
                }
                
                // Check soil humidity
                if (humiditeActuelle > seuilHumidite) {
                    schedule.setStatus(ManualWateringSchedule.Status.FAILED);
                    schedule.setLastError("Sol déjà humide (" + humiditeActuelle + "% > seuil: " + seuilHumidite + "%)");
                    schedule.setFinishedAt(now);
                    manualWateringScheduleRepository.save(schedule);
                    
                    if (email != null) {
                        try {
                            emailService.sendSoilWetNoWateringEmail(email, nomPlante, (int) humiditeActuelle);
                        } catch (Exception ex) {
                            log.error("Failed to send soil wet email", ex);
                        }
                    }
                    return;
                }
            }

            schedule.setStartedAt(now);
            schedule.setStopAt(now.plusSeconds(schedule.getDurationSeconds()));
            schedule.setStatus(ManualWateringSchedule.Status.RUNNING);
            manualWateringScheduleRepository.save(schedule);

            systemeArrosageStateService.updatePumpState(true, "MANUAL_SCHEDULE_" + schedule.getId());
            log.info("Arrosage manuel démarré (scheduleId={}, planteId={}, amountMl={}, durationSeconds={}, stopAt={})",
                    schedule.getId(),
                    schedule.getPlante() != null ? schedule.getPlante().getId() : null,
                    schedule.getAmountMl(),
                    schedule.getDurationSeconds(),
                    schedule.getStopAt());
        } catch (Exception e) {
            schedule.setStatus(ManualWateringSchedule.Status.FAILED);
            schedule.setLastError(e.getMessage());
            schedule.setFinishedAt(now);
            manualWateringScheduleRepository.save(schedule);
            log.error("Erreur lors du démarrage de l'arrosage manuel (scheduleId={})", schedule.getId(), e);
        }
    }

    private void stopManualSchedule(ManualWateringSchedule schedule, LocalDateTime now) {
        try {
            systemeArrosageStateService.updatePumpState(false, "MANUAL_SCHEDULE_" + schedule.getId());
            schedule.setStatus(ManualWateringSchedule.Status.DONE);
            schedule.setFinishedAt(now);
            manualWateringScheduleRepository.save(schedule);
            log.info("Arrosage manuel terminé (scheduleId={})", schedule.getId());
        } catch (Exception e) {
            schedule.setStatus(ManualWateringSchedule.Status.FAILED);
            schedule.setLastError(e.getMessage());
            schedule.setFinishedAt(now);
            manualWateringScheduleRepository.save(schedule);
            log.error("Erreur lors de l'arrêt de l'arrosage manuel (scheduleId={})", schedule.getId(), e);
        }
    }
}