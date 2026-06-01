package com.project.backend.restcontroller;

import com.project.backend.entites.*;
import com.project.backend.repository.*;
import com.project.backend.service.EmailService;
import com.project.backend.service.SystemeArrosageStateService;
import com.project.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/planning")
@CrossOrigin(origins = "*")
public class PlanningController {

    @Autowired
    private PlanArrosageAccepteRepository planRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PlanteRepository planteRepository;

    @Autowired
    private CultureRepository cultureRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.backend.url:http://localhost:8082}")
    private String backendUrl;

    /**
     * Envoie un email avec le plan d'arrosage quand une plante est ajoutée (mode automatique)
     */
    @PostMapping("/proposer/{planteId}")
    public ResponseEntity<?> proposerPlan(@PathVariable Long planteId, 
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).body("Non authentifié");
            }
            
            User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Plante plante = planteRepository.findById(planteId)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

            // Chercher la culture par nom de plante, sinon par type de culture, sinon par catégorie
            Culture culture = cultureRepository.findByNomPlante(plante.getNom())
                .orElseGet(() -> cultureRepository.findByTypeCulture(plante.getNom())
                .orElseGet(() -> cultureRepository.findByTypeCulture(plante.getCategorie())
                .orElseGet(() -> {
                    Culture newCulture = Culture.fromType(plante.getNom());
                    return cultureRepository.save(newCulture);
                })));

            // Générer les URLs d'acceptation/refus
            String acceptUrl = backendUrl + "/api/planning/accepter?userId=" + user.getId() + 
                             "&planteId=" + planteId + "&cultureId=" + culture.getId();
            String rejectUrl = backendUrl + "/api/planning/refuser?userId=" + user.getId() + 
                             "&planteId=" + planteId;

            // Envoyer l'email
            emailService.sendPlanningPropositionEmail(
                user.getEmail(),
                plante.getNom(),
                culture.getFrequence(),
                culture.getDureeArrosage(),
                culture.getBesoinEau(),
                acceptUrl,
                rejectUrl
            );

            Map<String, String> response = new HashMap<>();
            response.put("message", "Plan d'arrosage proposé envoyé par email");
            response.put("plante", plante.getNom());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Accepte le plan d'arrosage (appelé depuis l'email)
     */
    @GetMapping("/accepter")
    public ResponseEntity<?> accepterPlan(@RequestParam Long userId, 
                                         @RequestParam Long planteId,
                                         @RequestParam Long cultureId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            Plante plante = planteRepository.findById(planteId)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

            Culture culture = cultureRepository.findById(cultureId)
                .orElseThrow(() -> new RuntimeException("Culture non trouvée"));

            // Créer le plan accepté
            PlanArrosageAccepte plan = new PlanArrosageAccepte(
                user, plante, culture, 
                culture.getFrequence(), 
                culture.getDureeArrosage(), 
                culture.getBesoinEau()
            );
            planRepository.save(plan);

            // Créer une notification pour l'acceptation du plan
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setMessage("Plan d'arrosage automatique accepté pour " + plante.getNom());
            notification.setType("ACCEPTATION_PLAN");
            notification.setLu(false);
            notification.setDateEnvoi(new Date());
            notificationRepository.save(notification);

            // Retourner une belle page HTML de confirmation
            String htmlResponse = "<html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><style>" +
                "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4fcf7; color: #333; text-align: center; padding: 50px 20px; }" +
                ".card { background: white; padding: 40px 30px; border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.05); max-width: 400px; margin: 0 auto; }" +
                "h1 { color: #2e7d32; margin-top: 0; }" +
                ".icon { font-size: 60px; margin-bottom: 20px; }" +
                "</style></head><body>" +
                "<div class=\"card\">" +
                "<div class=\"icon\">✅</div>" +
                "<h1>Plan Accepté !</h1>" +
                "<p>Le plan d'arrosage pour <strong>" + plante.getNom() + "</strong> a été validé avec succès.</p>" +
                "<p style=\"color: #666; margin-top: 30px;\">Vous pouvez maintenant fermer cette page et retourner à l'application mobile pour voir le prochain arrosage.</p>" +
                "</div>" +
                "</body></html>";

            return ResponseEntity.ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body(htmlResponse);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Refuse le plan et suggère de passer en mode manuel (appelé depuis l'email)
     */
    @GetMapping("/refuser")
    public ResponseEntity<?> refuserPlan(@RequestParam Long userId, 
                                        @RequestParam Long planteId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            Plante plante = planteRepository.findById(planteId)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

            // Si le plan est refusé, on bascule automatiquement le système en mode MANUEL
            systemeArrosageStateService.updateSystemMode("MANUEL");

            // Créer une notification pour le refus du plan
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setMessage("Plan d'arrosage automatique refusé pour " + plante.getNom() + ". Système basculé en mode MANUEL.");
            notification.setType("REFUS_PLAN");
            notification.setLu(false);
            notification.setDateEnvoi(new Date());
            notificationRepository.save(notification);

            // Retourner une belle page HTML de refus
            String htmlResponse = "<html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><style>" +
                "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #fff9f9; color: #333; text-align: center; padding: 50px 20px; }" +
                ".card { background: white; padding: 40px 30px; border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.05); max-width: 400px; margin: 0 auto; }" +
                "h1 { color: #c62828; margin-top: 0; }" +
                ".icon { font-size: 60px; margin-bottom: 20px; }" +
                "</style></head><body>" +
                "<div class=\"card\">" +
                "<div class=\"icon\">❌</div>" +
                "<h1>Plan Refusé</h1>" +
                "<p>Le plan d'arrosage automatique pour <strong>" + plante.getNom() + "</strong> a été refusé.</p>" +
                "<p>Veuillez basculer en mode <strong>Manuel</strong> dans l'application pour configurer l'arrosage vous-même.</p>" +
                "<p style=\"color: #666; margin-top: 30px;\">Vous pouvez maintenant fermer cette page et retourner à l'application mobile.</p>" +
                "</div>" +
                "</body></html>";

            return ResponseEntity.ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body(htmlResponse);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Récupère le plan accepté pour une plante (pour afficher sur la carte)
     */
    @GetMapping("/actif/{planteId}")
    public ResponseEntity<?> getPlanActif(@PathVariable Long planteId,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Plante plante = planteRepository.findById(planteId)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

            Optional<PlanArrosageAccepte> plan = planRepository.findByUserAndPlanteAndActifTrue(user, plante);
            
            if (plan.isPresent()) {
                PlanArrosageAccepte p = plan.get();
                Map<String, Object> response = new HashMap<>();
                response.put("plante", plante.getNom());
                response.put("frequence", p.getFrequence());
                response.put("dureeMinutes", p.getDureeMinutes());
                response.put("quantiteEau", p.getQuantiteEau());
                response.put("prochainArrosage", p.getProchainArrosage());
                response.put("joursArrosage", p.getJoursArrosage());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Supprime un plan d'arrosage accepté
     */
    @DeleteMapping("/supprimer/{planteId}")
    public ResponseEntity<?> supprimerPlan(@PathVariable Long planteId,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Non authentifié"));
            }

            User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Plante plante = planteRepository.findById(planteId)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

            planRepository.deleteByUserAndPlante(user, plante);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Plan d'arrosage supprimé");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
