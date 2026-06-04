package com.project.backend.service;

import com.project.backend.entites.SensorData;
import com.project.backend.entites.SystemeArrosageState;
import com.project.backend.entites.User;
import com.project.backend.repository.SensorDataRepository;
import com.project.backend.repository.SystemeArrosageStateRepository;
import com.project.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class SystemeArrosageStateService {

    @Autowired
    private SystemeArrosageStateRepository repository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    /**
     * Récupère l'état du système (async pour compatibilité avec l'ancien code Firebase)
     */
    public CompletableFuture<SystemeArrosageState> getSystemState() {
        return CompletableFuture.supplyAsync(() -> {
            Optional<SystemeArrosageState> state = repository.findByDeviceId("default");
            return state.orElseGet(() -> {
                // Créer l'état par défaut s'il n'existe pas
                SystemeArrosageState defaultState = new SystemeArrosageState("default");
                return repository.save(defaultState);
            });
        });
    }

    /**
     * Met à jour le mode du système (AUTO/MANUEL)
     */
    @Transactional
    public void updateSystemMode(String mode) {
        Optional<SystemeArrosageState> stateOpt = repository.findByDeviceId("default");
        SystemeArrosageState state = stateOpt.orElseGet(() -> new SystemeArrosageState("default"));
        state.setModeActif(mode);
        state.setDernierChangement(LocalDateTime.now());
        repository.save(state);
    }

    /**
     * Met à jour l'état de la pompe
     */
    @Transactional
    public void updatePumpState(boolean activate, String userId) {
        Optional<SystemeArrosageState> stateOpt = repository.findByDeviceId("default");
        SystemeArrosageState state = stateOpt.orElseGet(() -> new SystemeArrosageState("default"));
        
        Boolean previousState = state.getPompeActive();
        if (previousState == null) {
            previousState = false;
        }
        
        state.setPompeActive(activate);
        state.setDernierChangementPar(userId);
        state.setDernierChangement(LocalDateTime.now());
        repository.save(state);

        // Send email on transition
        if (previousState != activate) {
            try {
                List<User> users = userRepository.findAll();
                for (User user : users) {
                    if (activate) {
                        emailService.sendPumpStartedEmail(user.getEmail(), userId);
                    } else {
                        emailService.sendPumpStoppedEmail(user.getEmail(), userId);
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to send pump transition email: " + e.getMessage());
            }
        }
    }

    /**
     * Sauvegarde les données des capteurs
     * @param tauxHumidite Taux d'humidité
     * @param niveauEau Niveau d'eau
     * @param niveauGaz @Deprecated - Le capteur de gaz a été retiré, ce paramètre est ignoré.
     */
    @Transactional
    public void saveSensorData(Double tauxHumidite, Double niveauEau, @Deprecated Double niveauGaz) {
        Optional<SystemeArrosageState> stateOpt = repository.findByDeviceId("default");
        SystemeArrosageState state = stateOpt.orElseGet(() -> new SystemeArrosageState("default"));
        state.setTauxHumidite(tauxHumidite);
        state.setNiveauEau(niveauEau);
        state.setDerniereMesure(LocalDateTime.now());
        repository.save(state);

        // Historisation dans la table sensor_data
        SensorData history = new SensorData(
            niveauEau != null ? niveauEau.floatValue() : 0.0f,
            tauxHumidite != null ? tauxHumidite.intValue() : 0
        );
        sensorDataRepository.save(history);
    }

    /**
     * Récupère les dernières données des capteurs (async pour compatibilité)
     */
    public CompletableFuture<SensorDataDTO> getLatestSensorData() {
        return CompletableFuture.supplyAsync(() -> {
            Optional<SystemeArrosageState> stateOpt = repository.findByDeviceId("default");
            if (stateOpt.isPresent()) {
                SystemeArrosageState state = stateOpt.get();
                return new SensorDataDTO(
                    state.getTauxHumidite() != null ? state.getTauxHumidite().floatValue() : null,
                    state.getNiveauEau() != null ? state.getNiveauEau().floatValue() : null
                );
            }
            return new SensorDataDTO(null, null);
        });
    }

    /**
     * DTO pour les données des capteurs (compatibilité avec l'ancien code)
     */
    public static class SensorDataDTO {
        public Float tauxHumidite;
        public Float niveauEau;
        @Deprecated
        public Float niveauGaz = 0.0f; // Ignored and deprecated

        public SensorDataDTO(Float tauxHumidite, Float niveauEau) {
            this.tauxHumidite = tauxHumidite;
            this.niveauEau = niveauEau;
        }

        @Deprecated
        public SensorDataDTO(Float tauxHumidite, Float niveauEau, Float niveauGaz) {
            this.tauxHumidite = tauxHumidite;
            this.niveauEau = niveauEau;
            this.niveauGaz = 0.0f;
        }
    }
}
