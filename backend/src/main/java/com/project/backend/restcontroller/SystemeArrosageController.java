package com.project.backend.restcontroller;

import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.SystemeArrosageRepository;
import com.project.backend.service.SystemeArrosageService;
import com.project.backend.service.SystemeArrosageStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/systeme")
@CrossOrigin(origins = "*")
public class SystemeArrosageController {

    @Autowired
    private SystemeArrosageService systemeService;

    @Autowired
    private SystemeArrosageRepository systemeArrosageRepository;

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    @PostMapping("/declencher")
    public ResponseEntity<String> declencher(
            @RequestParam String systemeArrosageId,
            @RequestParam String idPompe,
            @RequestParam String idVanne,
            @RequestParam int duree,
            @RequestParam float volume) {
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + systemeArrosageId));
        systemeService.declencherArrosage(systeme, idPompe, idVanne, duree, volume);
        return ResponseEntity.ok("Arrosage déclenché");
    }

    @PostMapping("/arreter")
    public ResponseEntity<String> arreter(
            @RequestParam String idPompe,
            @RequestParam String idVanne) {
        systemeService.arretArrosage(idPompe, idVanne);
        return ResponseEntity.ok("Arrosage arrêté");
    }

    @PutMapping("/seuil/{idSysteme}")
    public ResponseEntity<String> configurerSeuil(
            @PathVariable String idSysteme,
            @RequestParam float seuil) {
        systemeService.configurerSeuil(idSysteme, seuil);
        return ResponseEntity.ok("Seuil configuré à " + seuil + "%");
    }

    @PutMapping("/mode/{idSysteme}")
    public ResponseEntity<String> switchMode(
            @PathVariable String idSysteme,
            @RequestParam String modeActuel) {
        systemeService.switchMode(idSysteme, modeActuel);
        return ResponseEntity.ok("Mode changé");
    }

    @PostMapping("/verifier")
    public ResponseEntity<String> verifierEtDecider(
            @RequestParam String systemeArrosageId,
            @RequestParam float humidite,
            @RequestParam float seuil,
            @RequestParam String idPompe,
            @RequestParam String idVanne,
            @RequestParam(required = false) String typeCulture,
            @RequestParam(required = false) String typeSol,
            @RequestParam(required = false) String localisation,
            @RequestParam(required = false) String userId) {

        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + systemeArrosageId));
        systemeService.verifierHumiditeEtDecider(
                systeme, humidite, seuil, idPompe, idVanne,
                typeCulture, localisation, userId
        );
        return ResponseEntity.ok("Vérification effectuée");
    }

    @GetMapping("/etat")
    public ResponseEntity<?> getEtat() {
        return systemeArrosageStateService.getSystemState()
                .<ResponseEntity<?>>thenApply(ResponseEntity::ok)
                .exceptionally(ex -> ResponseEntity.internalServerError().body("Erreur : " + ex.getMessage()))
                .join();
    }
}
