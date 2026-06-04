package com.project.backend.restcontroller;

import com.project.backend.entites.HistoriqueArrosage;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.entites.User;
import com.project.backend.repository.SystemeArrosageRepository;
import com.project.backend.repository.UserRepository;
import com.project.backend.service.HistoriqueArrosageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/enregistrer")
    public ResponseEntity<String> enregistrer(
            @RequestParam String systemeArrosageId,
            @RequestParam int duree,
            @RequestParam float volume,
            @AuthenticationPrincipal UserDetails userDetails) {
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(systemeArrosageId)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + systemeArrosageId));
        
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        
        historiqueService.enregistrerArrosage(systeme, duree, volume, user);
        return ResponseEntity.ok("Arrosage enregistré dans l'historique");
    }

    @GetMapping("/tous")
    public ResponseEntity<List<HistoriqueArrosage>> getHistorique(@AuthenticationPrincipal UserDetails userDetails) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return ResponseEntity.ok(historiqueService.getHistorique(user));
    }

    @GetMapping("/periode")
    public ResponseEntity<List<HistoriqueArrosage>> getParPeriode(
            @RequestParam long debut,
            @RequestParam long fin,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return ResponseEntity.ok(historiqueService.getHistoriqueParPeriode(debut, fin, user));
    }
}
