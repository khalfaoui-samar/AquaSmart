package com.project.backend.service;

import com.project.backend.dto.AnalyseRequest;
import com.project.backend.dto.AnalyseResponse;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.SystemeArrosageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.project.backend.service.HistoriqueArrosageService;

@Service
public class SystemeArrosageService {

    @Autowired private HistoriqueArrosageService historiqueService;
    @Autowired private ModuleDecisionService moduleDecisionService;
    @Autowired private SystemeArrosageRepository systemeArrosageRepository;
    @Autowired private SystemeArrosageStateService systemeArrosageStateService;

    public void declencherArrosage(SystemeArrosage systemeArrosage, String idPompe, String idVanne, int duree, float volume) {
        systemeArrosageStateService.updatePumpState(true, "system");
        systemeArrosageStateService.updateSystemMode("ACTIF");
        historiqueService.enregistrerArrosage(systemeArrosage, duree, volume);
    }

    public void arretArrosage(String idPompe, String idVanne) {
        systemeArrosageStateService.updatePumpState(false, "system");
        systemeArrosageStateService.updateSystemMode("ARRETE");
    }

    public void configurerSeuil(String idSysteme, float seuil) {
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(idSysteme)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + idSysteme));
        systeme.setSeuilHumidite(seuil);
        systemeArrosageRepository.save(systeme);
    }

    public void switchMode(String idSysteme, String modeActuel) {
        String nouveauMode = "MANUEL".equals(modeActuel) ? "AUTO" : "MANUEL";
        SystemeArrosage systeme = systemeArrosageRepository.findByIdSysteme(idSysteme)
                .orElseThrow(() -> new RuntimeException("Système d'arrosage non trouvé: " + idSysteme));
        systeme.setModeActif(nouveauMode);
        systemeArrosageRepository.save(systeme);
        systemeArrosageStateService.updateSystemMode(nouveauMode);
    }

    // ✅ Méthode corrigée — utilise analyserComplet() au lieu de analyserEtProposer()
    public void verifierHumiditeEtDecider(SystemeArrosage systemeArrosage, float humidite, float seuil,
                                          String idPompe, String idVanne,
                                          String typeCulture,
                                          String localisation, String userId) {

        // Construire la requête d'analyse
        AnalyseRequest request = new AnalyseRequest();
        request.setHumiditeActuelle(humidite);
        request.setNiveauEau(seuil);
        request.setTypeCulture(typeCulture != null ? typeCulture : "tomate");
        request.setLocalisation(localisation != null ? localisation : "Bizerte");
        request.setUserId(userId != null ? userId : "system");

        // Analyser et décider
        AnalyseResponse response = moduleDecisionService.analyserComplet(request);

        // Agir selon la décision
        if ("ARROSER".equals(response.getAction())) {
            declencherArrosage(systemeArrosage, idPompe, idVanne, response.getDureeRecommandee(), 10.0f);
        }
    }

    // ✅ Version simplifiée pour compatibilité avec l'ancien code
    public void verifierHumiditeEtDecider(SystemeArrosage systemeArrosage, float humidite, float seuil,
                                          String idPompe, String idVanne) {
        verifierHumiditeEtDecider(systemeArrosage, humidite, seuil, idPompe, idVanne,
                "tomate", "Bizerte", "system");
    }
}
