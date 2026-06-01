package com.project.backend.restcontroller;

import com.project.backend.entites.Culture;
import com.project.backend.service.CultureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cultures")
@CrossOrigin(origins = "*")
public class CultureController {

    @Autowired
    private CultureService cultureService;

    // ================================================================
    // CRUD ENDPOINTS
    // ================================================================

    @PostMapping
    public ResponseEntity<?> createCulture(@RequestBody Culture culture) {
        try {
            Culture created = cultureService.createCulture(culture);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/plante/{planteId}")
    public ResponseEntity<?> createCultureForPlante(@PathVariable Long planteId, @RequestBody Culture culture) {
        try {
            Culture created = cultureService.createCultureForPlante(planteId, culture);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Culture>> getAllCultures() {
        return ResponseEntity.ok(cultureService.getAllCultures());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCultureById(@PathVariable Long id) {
        return cultureService.getCultureById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/type/{typeCulture}")
    public ResponseEntity<?> getCultureByType(@PathVariable String typeCulture) {
        return cultureService.getCultureByType(typeCulture)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCulture(@PathVariable Long id, @RequestBody Culture culture) {
        try {
            Culture updated = cultureService.updateCulture(id, culture);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCulture(@PathVariable Long id) {
        try {
            cultureService.deleteCulture(id);
            return ResponseEntity.ok(Map.of("message", "Culture supprimée avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ================================================================
    // CULTURES PRÉDÉFINIES
    // ================================================================

    @GetMapping("/predefined")
    public ResponseEntity<List<Culture>> getPredefinedCultures() {
        return ResponseEntity.ok(cultureService.getPredefinedCultures());
    }

    @PostMapping("/predefined/{type}")
    public ResponseEntity<?> initializePredefinedCulture(
            @PathVariable String type,
            @RequestParam(required = false) Long planteId) {
        try {
            Culture created = cultureService.initializePredefinedCulture(type, planteId);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ================================================================
    // LOGIQUE MÉTIER
    // ================================================================

    @PostMapping("/{id}/verifier-arrosage")
    public ResponseEntity<?> verifierBesoinArrosage(@PathVariable Long id, @RequestParam float humidite) {
        return cultureService.getCultureById(id)
                .map(culture -> {
                    boolean besoinArrosage = cultureService.verifierBesoinArrosage(culture, humidite);
                    return ResponseEntity.ok(Map.of(
                            "culture", culture.getTypeCulture(),
                            "humiditeActuelle", humidite,
                            "seuilMin", culture.getSeuilHumiditeMin(),
                            "besoinArrosage", besoinArrosage
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/calculer-volume")
    public ResponseEntity<?> calculerVolumeEau(@PathVariable Long id, @RequestParam float surface) {
        return cultureService.getCultureById(id)
                .map(culture -> {
                    float volume = cultureService.calculerVolumeEau(culture, surface);
                    return ResponseEntity.ok(Map.of(
                            "culture", culture.getTypeCulture(),
                            "surfaceM2", surface,
                            "volumeEauL", volume,
                            "besoinEau", culture.getBesoinEau()
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/validate-plant")
    public ResponseEntity<?> validatePlantName(@RequestParam String name) {
        boolean valid = cultureService.isKnownPlantName(name);
        List<String> suggestions = valid ? List.of() : cultureService.suggestPlantNames(name, 5);
        return ResponseEntity.ok(Map.of(
                "valid", valid,
                "suggestions", suggestions
        ));
    }
}
