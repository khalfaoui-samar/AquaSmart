package com.project.backend.service;

import com.project.backend.entites.DeviceState;
import com.project.backend.entites.DonneesMeteo;
import com.project.backend.repository.DeviceStateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IrrigationLogicService {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private PushNotificationService notificationService;

    @Autowired
    private DeviceStateRepository deviceStateRepository;

    // Seuils
    private final float EMPTY_RESERVOIR_DISTANCE = 15.0f;
    private final int   GAS_DANGER_LEVEL         = 0;
    private final int   SOIL_DRY_THRESHOLD       = 40; // % humidité min

    // Localisation par défaut (peut être dynamique plus tard)
    private final String LOCALISATION_DEFAUT = "Bizerte";

    public void processSensorData(Float distance, Integer soilMoisture, Integer gasLevel) {
        DeviceState state = getDeviceState();

        // 1. ⛔ DANGER GAZ (priorité absolue)
        if (gasLevel != null && gasLevel == GAS_DANGER_LEVEL) {
            notificationService.sendTopicNotification(
                    "alerts",
                    "🚨 DANGER GAZ 🚨",
                    "Fuite de gaz détectée ! Pompe sécurisée."
            );
            forcePumpOff(state);
            return;
        }

        // 2. ⛔ RÉSERVOIR VIDE
        if (distance != null && distance > EMPTY_RESERVOIR_DISTANCE) {
            notificationService.sendTopicNotification(
                    "alerts",
                    "💧 Réservoir Vide",
                    "Niveau d'eau insuffisant. Veuillez remplir le réservoir."
            );
            forcePumpOff(state);
            return;
        }

        // 3. ✅ MODE AUTOMATIQUE
        if (state.getIsAutomaticMode()) {

            boolean solSec = soilMoisture != null && soilMoisture < SOIL_DRY_THRESHOLD;

            if (solSec) {

                // ✅ Vérifier météo avec la nouvelle méthode
                DonneesMeteo meteo = weatherService.getMeteoActuelle(LOCALISATION_DEFAUT);
                boolean pluiePrevue = meteo != null && meteo.isPluiePrevue();

                if (pluiePrevue) {
                    notificationService.sendTopicNotification(
                            "alerts",
                            "🌧️ Pluie prévue",
                            "Arrosage annulé car de la pluie est attendue."
                    );
                    forcePumpOff(state);
                    return;
                }

                // Sol sec + pas de pluie → arroser
                if (!state.getIsPumpOn()) {
                    if (!state.getPumpActionConfirmed()) {
                        notificationService.sendTopicNotification(
                                "alerts",
                                "🌱 Sol sec détecté",
                                "Le sol est sec (" + soilMoisture + "%). Confirmez l'arrosage depuis l'application."
                        );
                    } else {
                        state.setIsPumpOn(true);
                        state.setPumpActionConfirmed(false);
                        deviceStateRepository.save(state);
                        notificationService.sendTopicNotification(
                                "alerts",
                                "✅ Arrosage Démarré",
                                "L'arrosage automatique a commencé."
                        );
                    }
                }

            } else {
                // Sol humide → arrêter pompe
                if (state.getIsPumpOn()) {
                    forcePumpOff(state);
                    notificationService.sendTopicNotification(
                            "alerts",
                            "🌿 Sol Humide",
                            "L'arrosage s'est arrêté, le sol est humide (" + soilMoisture + "%)."
                    );
                }
            }
        }
    }

    private void forcePumpOff(DeviceState state) {
        if (state.getIsPumpOn()) {
            state.setIsPumpOn(false);
            deviceStateRepository.save(state);
        }
    }

    public DeviceState getDeviceState() {
        List<DeviceState> states = deviceStateRepository.findAll();
        if (states.isEmpty()) {
            DeviceState newState = new DeviceState();
            return deviceStateRepository.save(newState);
        }
        return states.get(0);
    }
}