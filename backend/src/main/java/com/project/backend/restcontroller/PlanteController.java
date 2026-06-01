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
    public ResponseEntity<?> createPlante(@RequestBody Plante plante) {
        try {
            Plante created = planteService.createPlante(plante);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Plante>> getAllPlantes() {
        return ResponseEntity.ok(planteService.getAllPlantes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPlanteById(@PathVariable Long id) {
        return planteService.getPlanteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/nom/{nom}")
    public ResponseEntity<?> getPlanteByNom(@PathVariable String nom) {
        return planteService.getPlanteByNom(nom)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePlante(@PathVariable Long id, @RequestBody Plante plante) {
        try {
            Plante updated = planteService.updatePlante(id, plante);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlante(@PathVariable Long id) {
        try {
            planteService.deletePlante(id);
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
    public ResponseEntity<List<Plante>> searchPlantes(@RequestParam String nom) {
        return ResponseEntity.ok(planteService.searchPlantesByNom(nom));
    }

    @GetMapping("/categorie/{categorie}")
    public ResponseEntity<List<Plante>> getPlantesByCategorie(@PathVariable String categorie) {
        return ResponseEntity.ok(planteService.getPlantesByCategorie(categorie));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(planteService.getCategories());
    }
}
