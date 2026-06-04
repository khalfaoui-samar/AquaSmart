package com.project.backend.restcontroller;

import com.project.backend.entites.Culture;
import com.project.backend.entites.PlanArrosageAccepte;
import com.project.backend.entites.SystemeArrosageState;
import com.project.backend.repository.PlanArrosageAccepteRepository;
import com.project.backend.service.SystemeArrosageStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/esp32")
@CrossOrigin(origins = "*")
public class Esp32Controller {

    @Autowired
    private PlanArrosageAccepteRepository planRepository;

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    @GetMapping("/config/{adresseMac}")
    public CompletableFuture<ResponseEntity<?>> getConfig(@PathVariable String adresseMac) {
        return systemeArrosageStateService.getSystemState()
                .<ResponseEntity<?>>thenApply(state -> {
                    boolean etatPompeManuel = state.getPompeActive() != null ? state.getPompeActive() : false;
                    String modeActif = state.getModeActif() != null ? state.getModeActif() : "AUTO";
                    String modeFonctionnement = etatPompeManuel
                            ? "MANUEL"
                            : ("MANUEL".equalsIgnoreCase(modeActif) ? "MANUEL" : "AUTOMATIQUE");

                    // Retrieve thresholds from active plans if any exist
                    List<PlanArrosageAccepte> plans = planRepository.findAll();
                    Optional<PlanArrosageAccepte> activePlan = plans.stream()
                            .filter(PlanArrosageAccepte::isActif)
                            .findFirst();

                    int seuilHumiditeMin = 30;
                    int seuilHumiditeMax = 70;
                    boolean planningActif = false;

                    if (activePlan.isPresent()) {
                        Culture culture = activePlan.get().getCulture();
                        if (culture != null) {
                            seuilHumiditeMin = (int) culture.getSeuilHumiditeMin();
                            seuilHumiditeMax = (int) culture.getSeuilHumiditeMax();
                        }
                        planningActif = true;
                    }

                    boolean planningActifForDevice = planningActif || etatPompeManuel;

                    Map<String, Object> response = new HashMap<>();
                    response.put("modeFonctionnement", modeFonctionnement);
                    response.put("etatPompeManuel", etatPompeManuel);
                    response.put("seuilHumiditeMin", seuilHumiditeMin);
                    response.put("seuilHumiditeMax", seuilHumiditeMax);
                    response.put("seuilNiveauEauMin", 20.0);
                    response.put("seuilNiveauEauMax", 100.0);
                    response.put("dureeMaxPompeSecondes", 180);
                    response.put("intervalleLectureSecondes", 2);
                    response.put("planningActif", planningActifForDevice);

                    return ResponseEntity.ok(response);
                })
                .exceptionally(ex -> ResponseEntity.internalServerError()
                        .body(Map.of("error", ex.getMessage())));
    }

    @PostMapping("/mesure")
    public ResponseEntity<?> receiveMesure(@RequestBody Map<String, Object> payload) {
        try {
            Double humiditeSol = payload.get("humiditeSol") != null ? Double.valueOf(payload.get("humiditeSol").toString()) : null;
            Double niveauEau = payload.get("niveauEau") != null ? Double.valueOf(payload.get("niveauEau").toString()) : null;

            systemeArrosageStateService.saveSensorData(humiditeSol, niveauEau, null);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Mesure reçue avec succès"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}