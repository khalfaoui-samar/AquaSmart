package com.project.backend.restcontroller;

import com.project.backend.entites.Plante;
import com.project.backend.entites.User;
import com.project.backend.repository.PlanteRepository;
import com.project.backend.repository.UserRepository;
import com.project.backend.service.EmailService;
import com.project.backend.service.PlanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plantes")
public class PlanteController {

    @Autowired
    private PlanteService planteService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlanteRepository planteRepository;

    @Value("${app.base-url:http://localhost:8082}")
    private String appBaseUrl;

    // ================================================================
    // CRUD ENDPOINTS
    // ================================================================

    @PostMapping
    public ResponseEntity<?> createPlante(
            @RequestBody Plante plante,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            User user = null;
            if (userDetails != null) {
                user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            }
            Plante created = planteService.createPlante(plante, user);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Plante>> getAllPlantes(@AuthenticationPrincipal UserDetails userDetails) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return ResponseEntity.ok(planteService.getAllPlantes(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPlanteById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        final User user = (userDetails != null)
                ? userRepository.findByEmail(userDetails.getUsername()).orElse(null)
                : null;
        return planteService.getPlanteById(id)
                .map(p -> {
                    if (user != null && p.getUser() != null && !p.getUser().getId().equals(user.getId())) {
                        return ResponseEntity.status(403).body(Map.of("error", "Accès refusé"));
                    }
                    return ResponseEntity.ok(p);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/nom/{nom}")
    public ResponseEntity<?> getPlanteByNom(
            @PathVariable String nom,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return planteService.getPlanteByNom(nom, user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePlante(
            @PathVariable Long id,
            @RequestBody Plante plante,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            User user = null;
            if (userDetails != null) {
                user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            }
            Plante updated = planteService.updatePlante(id, plante, user);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlante(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            User user = null;
            if (userDetails != null) {
                user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            }
            planteService.deletePlante(id, user);
            return ResponseEntity.ok(Map.of("message", "Plante supprimée avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ================================================================
    // RECHERCHE ET FILTRES
    // ================================================================

    @GetMapping("/search")
    public ResponseEntity<List<Plante>> searchPlantes(
            @RequestParam String nom,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return ResponseEntity.ok(planteService.searchPlantesByNom(nom, user));
    }

    @GetMapping("/categorie/{categorie}")
    public ResponseEntity<List<Plante>> getPlantesByCategorie(
            @PathVariable String categorie,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = null;
        if (userDetails != null) {
            user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return ResponseEntity.ok(planteService.getPlantesByCategorie(categorie, user));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(planteService.getCategories());
    }
}
