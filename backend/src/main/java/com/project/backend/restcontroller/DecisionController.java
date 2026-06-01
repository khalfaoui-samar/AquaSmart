package com.project.backend.restcontroller;

import com.project.backend.service.DecisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/decision")
@CrossOrigin(origins = "*")
public class DecisionController {

    @Autowired
    private DecisionService decisionService;

    /**
     * Endpoint principal : Prendre une décision d'irrigation pour un système
     */
    @PostMapping("/evaluer/{systemeArrosageId}")
    public ResponseEntity<?> evaluerDecision(
            @PathVariable Long systemeArrosageId,
            @RequestParam(required = false) Long userId) {
        try {
            DecisionService.DecisionResult result = decisionService.prendreDecision(systemeArrosageId, userId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", e.getMessage(),
                            "arrosageDeclenche", false,
                            "decision", "ERREUR"
                    ));
        }
    }

    /**
     * Évaluer tous les systèmes en mode AUTO
     */
    @PostMapping("/evaluer-tous")
    public ResponseEntity<?> evaluerTousLesSystemes(@RequestParam(required = false) Long userId) {
        try {
            decisionService.verifierTousLesSystemes(userId);
            return ResponseEntity.ok(Map.of(
                    "message", "Évaluation terminée pour tous les systèmes en mode AUTO",
                    "status", "SUCCESS"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Forcer un arrosage manuel (bypass la logique automatique)
     */
    @PostMapping("/forcer-arrosage/{systemeArrosageId}")
    public ResponseEntity<?> forcerArrosage(
            @PathVariable Long systemeArrosageId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "Forçage manuel") String raison) {
        try {
            DecisionService.DecisionResult result = decisionService.forcerArrosage(systemeArrosageId, userId, raison);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", e.getMessage(),
                            "arrosageDeclenche", false
                    ));
        }
    }

    /**
     * Arrêter la pompe après arrosage
     */
    @PostMapping("/arreter-pompe/{systemeArrosageId}")
    public ResponseEntity<?> arreterPompe(@PathVariable Long systemeArrosageId) {
        try {
            decisionService.arreterPompe(systemeArrosageId);
            return ResponseEntity.ok(Map.of(
                    "message", "Pompe arrêtée avec succès",
                    "systemeArrosageId", systemeArrosageId
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Obtenir l'état actuel d'un système (sans prendre de décision)
     */
    @GetMapping("/etat/{systemeArrosageId}")
    public ResponseEntity<?> getEtatSysteme(@PathVariable Long systemeArrosageId) {
        try {
            DecisionService.DecisionResult etat = decisionService.getEtatSysteme(systemeArrosageId);
            return ResponseEntity.ok(etat);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Vérifier si un arrosage est recommandé (check rapide)
     */
    @GetMapping("/recommandation/{systemeArrosageId}")
    public ResponseEntity<?> checkRecommandation(@PathVariable Long systemeArrosageId) {
        try {
            DecisionService.DecisionResult result = decisionService.prendreDecision(systemeArrosageId, null);

            return ResponseEntity.ok(Map.of(
                    "recommande", result.arrosageDeclenche,
                    "decision", result.decision,
                    "raison", result.raison,
                    "humiditeActuelle", result.humiditeActuelle,
                    "seuilDeclenchement", result.seuilDeclenchement,
                    "pluiePrevue", result.pluiePrevue,
                    "typeSol", result.typeSol
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "recommande", false,
                            "error", e.getMessage()
                    ));
        }
    }
}
