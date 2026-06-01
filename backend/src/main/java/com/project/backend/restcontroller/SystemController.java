package com.project.backend.restcontroller;

import com.project.backend.entites.SystemeArrosageState;
import com.project.backend.service.SystemeArrosageStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = "*")
public class SystemController {

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    // ================================================================
    // ENDPOINTS POUR FLUTTER (Lecture de l'état système)
    // ================================================================

    @GetMapping("/state")
    public CompletableFuture<ResponseEntity<?>> getSystemState() {
        return systemeArrosageStateService.getSystemState()
                .<ResponseEntity<?>>thenApply(state -> {
                    String mode = state.getModeActif();
                    if (mode == null || mode.isBlank()) {
                        mode = "AUTO";
                    }
                    
                    Map<String, Object> response = Map.of(
                            "pumpOn", state.getPompeActive() != null ? state.getPompeActive() : false,
                            "modeActif", mode,
                            "mode", mode,
                            "isAutomaticMode", "AUTO".equalsIgnoreCase(mode),
                            "humidite", state.getTauxHumidite() != null ? state.getTauxHumidite() : 0,
                            "niveauEau", state.getNiveauEau() != null ? state.getNiveauEau() : 0.0
                    );
                    return ResponseEntity.ok(response);
                })
                .exceptionally(ex -> ResponseEntity.internalServerError()
                        .body(Map.of("error", ex.getMessage())));
    }

    @GetMapping("/state/raw")
    public CompletableFuture<ResponseEntity<SystemeArrosageState>> getRawSystemState() {
        return systemeArrosageStateService.getSystemState()
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> ResponseEntity.internalServerError().build());
    }

    // ================================================================
    // ENDPOINTS POUR FLUTTER (Contrôle du mode AUTO/MANUEL)
    // ================================================================

    @GetMapping("/mode")
    public CompletableFuture<ResponseEntity<?>> getSystemMode() {
        return systemeArrosageStateService.getSystemState()
                .<ResponseEntity<?>>thenApply(state -> {
                    String mode = state.getModeActif() != null ? state.getModeActif() : "AUTO";
                    Map<String, Object> response = Map.of(
                            "mode", mode,
                            "isAutomatic", "AUTO".equalsIgnoreCase(mode) || "AUTOMATIC".equalsIgnoreCase(mode)
                    );
                    return ResponseEntity.ok(response);
                })
                .exceptionally(ex -> ResponseEntity.internalServerError()
                        .body(Map.of("error", ex.getMessage())));
    }

    @PostMapping("/mode/auto")
    public ResponseEntity<?> setAutoMode() {
        try {
            systemeArrosageStateService.updateSystemMode("AUTO");
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Mode AUTO activé",
                    "mode", "AUTO"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur lors du changement de mode: " + e.getMessage()));
        }
    }

    @PostMapping("/mode/manual")
    public ResponseEntity<?> setManualMode(@RequestBody(required = false) Map<String, Object> body) {
        try {
            systemeArrosageStateService.updateSystemMode("MANUEL");

            // Optionnellement, définir l'état de la pompe si fourni
            Boolean pumpState = null;
            String userId = "flutter_app";

            if (body != null) {
                if (body.containsKey("etat")) {
                    pumpState = (Boolean) body.get("etat");
                } else if (body.containsKey("pumpOn")) {
                    pumpState = (Boolean) body.get("pumpOn");
                }
                
                if (body.containsKey("userId")) {
                    userId = (String) body.get("userId");
                }
            }

            if (pumpState != null) {
                systemeArrosageStateService.updatePumpState(pumpState, userId);
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Mode MANUEL activé",
                    "mode", "MANUEL",
                    "pumpOn", pumpState != null ? pumpState : false
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur lors du changement de mode: " + e.getMessage()));
        }
    }

    // ================================================================
    // ENDPOINTS POUR FLUTTER (Contrôle de la pompe)
    // ================================================================

    @PostMapping("/pump/on")
    public ResponseEntity<?> turnPumpOn(@RequestBody(required = false) Map<String, Object> body) {
        try {
            String uid = (body != null && body.containsKey("userId")) ? (String) body.get("userId") : "flutter_app";
            systemeArrosageStateService.updatePumpState(true, uid);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Pompe activée",
                    "pumpOn", true
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur lors de l'activation: " + e.getMessage()));
        }
    }

    @PostMapping("/pump/off")
    public ResponseEntity<?> turnPumpOff(@RequestBody(required = false) Map<String, Object> body) {
        try {
            String uid = (body != null && body.containsKey("userId")) ? (String) body.get("userId") : "flutter_app";
            systemeArrosageStateService.updatePumpState(false, uid);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Pompe désactivée",
                    "pumpOn", false
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur lors de la désactivation: " + e.getMessage()));
        }
    }

    @PostMapping("/pump/toggle")
    public ResponseEntity<?> togglePump(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Boolean> body) {
        try {
            Boolean activate = body.get("activate");
            if (activate == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Paramètre 'activate' requis"));
            }

            String uid = (userDetails != null && userDetails.getUsername() != null)
                    ? userDetails.getUsername()
                    : "flutter_app";
            systemeArrosageStateService.updatePumpState(activate, uid);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", activate ? "Pompe activée" : "Pompe désactivée",
                    "pumpOn", activate
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur: " + e.getMessage()));
        }
    }

    // ================================================================
    // ENDPOINT POUR ESP32 (Récupérer les commandes)
    // L'ESP32 appelle ce endpoint pour savoir s'il doit allumer la pompe
    // ================================================================

    @GetMapping("/commands")
    public CompletableFuture<ResponseEntity<?>> getCommandsForEsp() {
        return systemeArrosageStateService.getSystemState()
                .<ResponseEntity<?>>thenApply(state -> {
                    Map<String, Object> response = Map.of(
                            "modeActif", state.getModeActif() != null ? state.getModeActif() : "AUTO",
                            "pumpOn", state.getPompeActive() != null ? state.getPompeActive() : false,
                            "timestamp", System.currentTimeMillis()
                    );
                    return ResponseEntity.ok(response);
                })
                .exceptionally(ex -> ResponseEntity.internalServerError()
                        .body(Map.of("error", ex.getMessage())));
    }
}
