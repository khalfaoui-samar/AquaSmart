package com.project.backend.restcontroller;

import com.project.backend.service.SystemeArrosageStateService;
import com.project.backend.service.SystemeArrosageStateService.SensorDataDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/sensors")
@CrossOrigin(origins = "*")
public class SensorController {

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    // ================================================================
    // ENDPOINTS POUR FLUTTER (Lecture des données)
    // ================================================================

    @GetMapping("/data")
    public CompletableFuture<ResponseEntity<?>> getSensorData() {
        return systemeArrosageStateService.getLatestSensorData()
                .<ResponseEntity<?>>thenApply(data -> {
                    if (data != null) {
                        // Mapper vers le format attendu par Flutter (en utilisant des types numériques)
                        Map<String, Object> response = Map.of(
                                "soilMoisture", data.tauxHumidite != null ? data.tauxHumidite : 0.0,
                                "distance", data.niveauEau != null ? data.niveauEau : 0.0,
                                "humidity", data.tauxHumidite != null ? data.tauxHumidite : 0.0,
                                "waterLevel", data.niveauEau != null ? data.niveauEau : 0.0
                        );
                        return ResponseEntity.ok(response);
                    }
                    return ResponseEntity.notFound().build();
                })
                .exceptionally(ex -> ResponseEntity.internalServerError()
                        .body(Map.of("error", ex.getMessage())));
    }

    @GetMapping("/data/raw")
    public CompletableFuture<ResponseEntity<?>> getRawSensorData() {
        return systemeArrosageStateService.getLatestSensorData()
                .<ResponseEntity<?>>thenApply(data -> {
                    if (data != null) {
                        return ResponseEntity.ok(data);
                    }
                    return ResponseEntity.notFound().build();
                })
                .exceptionally(ex -> ResponseEntity.internalServerError().build());
    }

    // ================================================================
    // ENDPOINT POUR ESP32 (Écriture des données)
    // Route publique pour l'ESP32 (peut être sécurisée par API key si besoin)
    // ================================================================

    @PostMapping("/data")
    public ResponseEntity<?> receiveSensorData(@RequestBody SensorDataDTO data) {
        try {
            // Validation des données (tauxHumidite et niveauEau uniquement)
            if (data.tauxHumidite == null && data.niveauEau == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Au moins une valeur de capteur (humidité ou eau) est requise"));
            }

            // Sauvegarder dans MySQL (le 3e paramètre pour le gaz est deprecated et ignoré)
            systemeArrosageStateService.saveSensorData(
                data.tauxHumidite != null ? data.tauxHumidite.doubleValue() : null,
                data.niveauEau != null ? data.niveauEau.doubleValue() : null,
                null
            );

            // Répondre avec succès
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Données capteurs reçues et enregistrées"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur lors du traitement: " + e.getMessage()));
        }
    }

    // ================================================================
    // ENDPOINT POUR ESP32 (Alternative avec Map pour plus de flexibilité)
    // ================================================================

    @PostMapping("/data/esp")
    public ResponseEntity<?> receiveEspData(@RequestBody Map<String, Object> payload) {
        try {
            // Extraction des données de l'ESP32 (format flexible)
            Float tauxHumidite = extractFloat(payload, "tauxHumidite", "moisture", "humidite", "humidity");
            Float niveauEau = extractFloat(payload, "niveauEau", "waterLevel", "distance", "niveau_eau");
            // @Deprecated gaz - le capteur de gaz a été retiré, cette valeur est ignorée

            if (tauxHumidite == null && niveauEau == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Aucune donnée valide reçue"));
            }

            // Sauvegarder dans MySQL (le 3e paramètre pour le gaz est deprecated et ignoré)
            systemeArrosageStateService.saveSensorData(
                tauxHumidite != null ? tauxHumidite.doubleValue() : null,
                niveauEau != null ? niveauEau.doubleValue() : null,
                null
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Données ESP32 enregistrées"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ================================================================
    // Méthodes utilitaires pour l'extraction flexible
    // ================================================================

    private Float extractFloat(Map<String, Object> payload, String... keys) {
        for (String key : keys) {
            if (payload.containsKey(key)) {
                Object value = payload.get(key);
                if (value instanceof Number) {
                    return ((Number) value).floatValue();
                }
                if (value instanceof String) {
                    try {
                        return Float.parseFloat((String) value);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return null;
    }

    private Integer extractInt(Map<String, Object> payload, String... keys) {
        for (String key : keys) {
            if (payload.containsKey(key)) {
                Object value = payload.get(key);
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                if (value instanceof String) {
                    try {
                        return Integer.parseInt((String) value);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return null;
    }
}