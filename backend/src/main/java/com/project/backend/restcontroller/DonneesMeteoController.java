package com.project.backend.restcontroller;

import com.project.backend.entites.DonneesMeteo;
import com.project.backend.service.DonneesMeteoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meteo")
@CrossOrigin(origins = "*")
public class DonneesMeteoController {

    @Autowired
    private DonneesMeteoService donneesMeteoService;

    @PostMapping
    public ResponseEntity<DonneesMeteo> createDonneesMeteo(@RequestBody DonneesMeteo donneesMeteo) {
        DonneesMeteo created = donneesMeteoService.createDonneesMeteo(donneesMeteo);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<DonneesMeteo>> getAllDonneesMeteo() {
        return ResponseEntity.ok(donneesMeteoService.getAllDonneesMeteo());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDonneesMeteoById(@PathVariable Long id) {
        return donneesMeteoService.getDonneesMeteoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/latest")
    public ResponseEntity<?> getLatestDonneesMeteo() {
        DonneesMeteo latest = donneesMeteoService.getLatestDonneesMeteo();
        if (latest == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(latest);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<DonneesMeteo>> getDonneesMeteoByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date debut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date fin) {
        return ResponseEntity.ok(donneesMeteoService.getDonneesMeteoByDateRange(debut, fin));
    }

    @GetMapping("/rain/{pluiePrevue}")
    public ResponseEntity<List<DonneesMeteo>> getRainForecast(@PathVariable boolean pluiePrevue) {
        return ResponseEntity.ok(donneesMeteoService.getRainForecast(pluiePrevue));
    }

    @GetMapping("/high-temp/{seuil}")
    public ResponseEntity<List<DonneesMeteo>> getHighTemperatures(@PathVariable float seuil) {
        return ResponseEntity.ok(donneesMeteoService.getHighTemperatures(seuil));
    }

    @GetMapping("/high-humidity/{seuil}")
    public ResponseEntity<List<DonneesMeteo>> getHighHumidity(@PathVariable float seuil) {
        return ResponseEntity.ok(donneesMeteoService.getHighHumidity(seuil));
    }

    @GetMapping("/forecast/{days}")
    public ResponseEntity<List<DonneesMeteo>> getForecastForNextDays(@PathVariable int days) {
        return ResponseEntity.ok(donneesMeteoService.getForecastForNextDays(days));
    }

    @GetMapping("/irrigation-recommended")
    public ResponseEntity<Map<String, Boolean>> isIrrigationRecommended() {
        boolean recommended = donneesMeteoService.isIrrigationRecommended();
        return ResponseEntity.ok(Map.of("irrigationRecommended", recommended));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDonneesMeteo(@PathVariable Long id, @RequestBody DonneesMeteo donneesMeteo) {
        try {
            DonneesMeteo updated = donneesMeteoService.updateDonneesMeteo(id, donneesMeteo);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDonneesMeteo(@PathVariable Long id) {
        try {
            donneesMeteoService.deleteDonneesMeteo(id);
            return ResponseEntity.ok(Map.of("message", "Données météo supprimées avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
