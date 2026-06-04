package com.project.backend.service;

import com.project.backend.entites.Plante;
import com.project.backend.repository.PlanteRepository;
import com.project.backend.repository.CultureRepository;
import com.project.backend.repository.PlanArrosageAccepteRepository;
import com.project.backend.repository.ManualWateringScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;

@Service
public class PlanteService {

    @Autowired
    private PlanteRepository planteRepository;

    @Autowired
    private CultureRepository cultureRepository;

    @Autowired
    private PlanArrosageAccepteRepository planArrosageAccepteRepository;

    @Autowired
    private ManualWateringScheduleRepository manualWateringScheduleRepository;

    // ================================================================
    // CRUD OPERATIONS
    // ================================================================

    public Plante createPlante(Plante plante) {
        if (plante == null || plante.getNom() == null || plante.getNom().isBlank()) {
            throw new RuntimeException("Le nom de la plante est requis");
        }
        if (planteRepository.existsByNom(plante.getNom())) {
            throw new RuntimeException("Une plante avec ce nom existe déjà");
        }
        List<com.project.backend.entites.Culture> cultures = cultureRepository.findAll();
        if (!cultures.isEmpty()) {
            String wanted = normalize(plante.getNom());
            boolean known = cultures.stream().anyMatch(c ->
                    c != null && (
                            normalize(c.getNomPlante()).equals(wanted) ||
                                    normalize(c.getTypeCulture()).equals(wanted)
                    )
            );
            if (!known) {
                throw new RuntimeException("Plante inconnue: veuillez vérifier le nom de la plante");
            }
        }
        return planteRepository.save(plante);
    }

    private String normalize(String s) {
        if (s == null) return "";
        String trimmed = s.trim().toLowerCase();
        String normalized = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }

    public List<Plante> getAllPlantes() {
        return planteRepository.findAll();
    }

    public Optional<Plante> getPlanteById(Long id) {
        return planteRepository.findById(id);
    }

    public Optional<Plante> getPlanteByNom(String nom) {
        return planteRepository.findByNom(nom);
    }

    public Plante updatePlante(Long id, Plante planteDetails) {
        Plante plante = planteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));

        // Vérifier si le nouveau nom n'est pas déjà utilisé par une autre plante
        if (!plante.getNom().equals(planteDetails.getNom()) &&
                planteRepository.existsByNom(planteDetails.getNom())) {
            throw new RuntimeException("Une plante avec ce nom existe déjà");
        }

        plante.setNom(planteDetails.getNom());
        plante.setCategorie(planteDetails.getCategorie());
        plante.setImage(planteDetails.getImage());

        return planteRepository.save(plante);
    }

    @Transactional
    public void deletePlante(Long id) {
        Plante plante = planteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plante non trouvée"));
        
        // Remove referencing rows from plans_arrosage_acceptes
        planArrosageAccepteRepository.deleteByPlante(plante);

        // Remove referencing rows from manual_watering_schedules
        manualWateringScheduleRepository.deleteByPlante(plante);

        planteRepository.delete(plante);
    }

    // ================================================================
    // RECHERCHE AVANCÉE
    // ================================================================

    public List<Plante> searchPlantesByNom(String nom) {
        return planteRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<Plante> getPlantesByCategorie(String categorie) {
        return planteRepository.findByCategorie(categorie);
    }

    // ================================================================
    // CATÉGORIES PRÉDÉFINIES
    // ================================================================

    public List<String> getCategories() {
        return List.of("Légumes", "Fruits", "Fleurs", "Herbes", "Arbustes", "Graminées");
    }
}
