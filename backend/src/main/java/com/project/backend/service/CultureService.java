package com.project.backend.service;

import com.project.backend.entites.Culture;
import com.project.backend.entites.Plante;
import com.project.backend.repository.CultureRepository;
import com.project.backend.repository.PlanteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CultureService {

    @Autowired
    private CultureRepository cultureRepository;

    @Autowired
    private PlanteRepository planteRepository;

    // ================================================================
    // CRUD OPERATIONS
    // ================================================================

    public Culture createCulture(Culture culture) {
        if (cultureRepository.existsByTypeCulture(culture.getTypeCulture())) {
            throw new RuntimeException("Une culture avec ce type existe déjà");
        }
        return cultureRepository.save(culture);
    }

    public List<Culture> getAllCultures() {
        return cultureRepository.findAll();
    }

    public Optional<Culture> getCultureById(Long id) {
        return cultureRepository.findById(id);
    }

    public Optional<Culture> getCultureByType(String typeCulture) {
        return cultureRepository.findByTypeCulture(typeCulture);
    }

    public Culture updateCulture(Long id, Culture cultureDetails) {
        Culture culture = cultureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Culture non trouvée"));

        // Vérifier si le nouveau type n'est pas déjà utilisé par une autre culture
        if (!culture.getTypeCulture().equals(cultureDetails.getTypeCulture()) &&
                cultureRepository.existsByTypeCulture(cultureDetails.getTypeCulture())) {
            throw new RuntimeException("Une culture avec ce type existe déjà");
        }

        culture.setTypeCulture(cultureDetails.getTypeCulture());
        culture.setBesoinEau(cultureDetails.getBesoinEau());
        culture.setSeuilHumiditeMin(cultureDetails.getSeuilHumiditeMin());
        culture.setSeuilHumiditeMax(cultureDetails.getSeuilHumiditeMax());
        culture.setDureeArrosage(cultureDetails.getDureeArrosage());
        culture.setFrequence(cultureDetails.getFrequence());

        return cultureRepository.save(culture);
    }

    public void deleteCulture(Long id) {
        Culture culture = cultureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Culture non trouvée"));
        cultureRepository.delete(culture);
    }

    // ================================================================
    // RECHERCHE AVANCÉE
    // ================================================================

    public List<Culture> searchCulturesByType(String typeCulture) {
        return cultureRepository.findByTypeCultureContainingIgnoreCase(typeCulture);
    }

    // ================================================================
    // MÉTHODES MÉTIER
    // ================================================================

    public Culture createCultureForPlante(Long planteId, Culture culture) {
        return createCulture(culture);
    }

    public boolean verifierBesoinArrosage(Culture culture, float humiditeActuelle) {
        return humiditeActuelle < culture.getSeuilHumiditeMin();
    }

    public float calculerVolumeEau(Culture culture, float surfaceM2) {
        // Volume = besoin eau (L/m²/jour) × surface (m²) × multiplicateur (par défaut 1.0f)
        float multiplicateur = 1.0f;
        return culture.getBesoinEau() * surfaceM2 * multiplicateur;
    }

    public List<Culture> getPredefinedCultures() {
        // Retourne les cultures prédéfinies via la méthode statique
        return List.of(
                Culture.fromType("tomate"),
                Culture.fromType("blé"),
                Culture.fromType("maïs"),
                Culture.fromType("salade"),
                Culture.fromType("gazon")
        );
    }

    public Culture initializePredefinedCulture(String type, Long planteId) {
        Culture predefined = Culture.fromType(type);
        return createCulture(predefined);
    }

    public boolean isKnownPlantName(String rawName) {
        if (rawName == null) return false;
        String name = normalize(rawName);
        if (name.isBlank()) return false;

        List<Culture> cultures = cultureRepository.findAll();
        for (Culture c : cultures) {
            if (c == null) continue;
            if (normalize(c.getNomPlante()).equals(name)) return true;
            if (normalize(c.getTypeCulture()).equals(name)) return true;
        }
        return false;
    }

    public List<String> suggestPlantNames(String rawQuery, int limit) {
        if (rawQuery == null) return List.of();
        String q = normalize(rawQuery);
        if (q.isBlank()) return List.of();

        return cultureRepository.findAll().stream()
                .map(Culture::getNomPlante)
                .filter(n -> n != null && !n.isBlank())
                .distinct()
                .filter(n -> normalize(n).contains(q))
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    private String normalize(String s) {
        if (s == null) return "";
        String trimmed = s.trim().toLowerCase();
        String normalized = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }
}
