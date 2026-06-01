package com.project.backend.restcontroller;

import com.project.backend.dto.AnalyseRequest;
import com.project.backend.dto.AnalyseResponse;
import com.project.backend.entites.DecisionHistorique;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.SystemeArrosageRepository;
import com.project.backend.service.ModuleDecisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/decision")
@CrossOrigin(origins = "*")
public class ModuleDecisionController {

    @Autowired
    private ModuleDecisionService moduleDecisionService;

    @Autowired
    private SystemeArrosageRepository systemeArrosageRepository;

    // ✅ Analyse complète — appelée par l'app Flutter
    @PostMapping("/analyser")
    public ResponseEntity<AnalyseResponse> analyser(
            @RequestBody AnalyseRequest request) {
        AnalyseResponse response = moduleDecisionService.analyserComplet(request);
        return ResponseEntity.ok(response);
    }

    // ✅ Mode Manuel — allumer/éteindre pompe depuis l'app
    @PostMapping("/manuel")
    public ResponseEntity<String> modeManuel(
            @RequestBody Map<String, Object> body) {
        String systemeArrosageId = (String) body.get("systemeArrosageId");
        String userId = (String) body.get("userId");
        boolean etat  = (Boolean) body.get("etat");
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + systemeArrosageId));
        moduleDecisionService.activerPompeManuel(systeme, userId, etat);
        return ResponseEntity.ok("Pompe " + (etat ? "allumée" : "éteinte") + " en mode Manuel");
    }

    // ✅ Revenir en mode Auto
    @PostMapping("/auto")
    public ResponseEntity<String> modeAuto() {
        moduleDecisionService.activerModeAuto();
        return ResponseEntity.ok("Mode AUTO activé");
    }

    // ✅ Historique des décisions
    @GetMapping("/historique")
    public ResponseEntity<List<DecisionHistorique>> getHistorique() {
        return ResponseEntity.ok(moduleDecisionService.getHistoriqueDecisions());
    }
}
