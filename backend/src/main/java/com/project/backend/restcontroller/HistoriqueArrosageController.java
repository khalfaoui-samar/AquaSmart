package com.project.backend.restcontroller;

import com.project.backend.entites.HistoriqueArrosage;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.SystemeArrosageRepository;
import com.project.backend.service.HistoriqueArrosageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historique")
@CrossOrigin(origins = "*")
public class HistoriqueArrosageController {

    @Autowired
    private HistoriqueArrosageService historiqueService;

    @Autowired
    private SystemeArrosageRepository systemeArrosageRepository;

    @PostMapping("/enregistrer")
    public ResponseEntity<String> enregistrer(
            @RequestParam String systemeArrosageId,
            @RequestParam int duree,
            @RequestParam float volume) {
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + systemeArrosageId));
        historiqueService.enregistrerArrosage(systeme, duree, volume);
        return ResponseEntity.ok("Arrosage enregistré dans l'historique");
    }

    @GetMapping("/tous")
    public ResponseEntity<List<HistoriqueArrosage>> getHistorique() {
        return ResponseEntity.ok(historiqueService.getHistorique());
    }

    @GetMapping("/periode")
    public ResponseEntity<List<HistoriqueArrosage>> getParPeriode(
            @RequestParam long debut,
            @RequestParam long fin) {
        return ResponseEntity.ok(historiqueService.getHistoriqueParPeriode(debut, fin));
    }
}
