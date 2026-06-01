package com.project.backend.service;

import com.project.backend.dto.AnalyseRequest;
import com.project.backend.dto.AnalyseResponse;
import com.project.backend.entites.Culture;
import com.project.backend.entites.DecisionHistorique;
import com.project.backend.entites.DonneesMeteo;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.DecisionHistoriqueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ModuleDecisionService {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private HistoriqueArrosageService historiqueService;

    @Autowired
    private DecisionHistoriqueRepository decisionHistoriqueRepository;

    @Autowired
    private SystemeArrosageStateService systemeArrosageStateService;

    public AnalyseResponse analyserComplet(AnalyseRequest request) {

        Culture culture = Culture.fromType(request.getTypeCulture());
        DonneesMeteo meteo = weatherService.getMeteoActuelle(request.getLocalisation());

        float seuilMin = culture.getSeuilHumiditeMin();
        float seuilMax = culture.getSeuilHumiditeMax();

        AnalyseResponse response = new AnalyseResponse();
        response.setHumiditeActuelle(request.getHumiditeActuelle());
        response.setSeuilMin(seuilMin);
        response.setSeuilMax(seuilMax);
        response.setFrequence(culture.getFrequence());
        response.setDureeRecommandee(culture.getDureeArrosage());

        if (meteo != null) {
            response.setPluiePrevue(meteo.isPluiePrevue());
            response.setTemperature(meteo.getTemperature());
        }

        if (request.getNiveauEau() < 20) {
            response.setAction("NE_PAS_ARROSER");
            response.setObservation("⚠️ Niveau du réservoir insuffisant (" +
                    (int)request.getNiveauEau() + "%). Remplissez le réservoir avant d'arroser.");
            response.setConseil("Vérifiez et remplissez le réservoir d'eau.");
            sauvegarderDecision(request, response);
            return response;
        }

        if (meteo != null && meteo.isPluiePrevue()) {
            response.setAction("NE_PAS_ARROSER");
            response.setObservation("🌧️ Pluie prévue pour aujourd'hui à " +
                    request.getLocalisation() + ". Arrosage non nécessaire.");
            response.setConseil("Profitez de la pluie ! Vérifiez demain.");
            sauvegarderDecision(request, response);
            return response;
        }

        if (request.getHumiditeActuelle() >= seuilMin) {
            response.setAction("NE_PAS_ARROSER");
            response.setObservation("✅ Humidité actuelle (" +
                    (int)request.getHumiditeActuelle() + "%) suffisante pour " +
                    culture.getTypeCulture() + " (seuil min: " + (int)seuilMin + "%).");

            if (meteo != null && meteo.getTemperature() > 35) {
                response.setConseil("🌡️ Température élevée (" + meteo.getTemperature() +
                        "°C). Surveillez l'humidité plus fréquemment.");
            } else {
                response.setConseil("Continuez à surveiller l'humidité régulièrement.");
            }

            sauvegarderDecision(request, response);
            return response;
        }

        response.setAction("ARROSER");
        response.setObservation("💧 Humidité actuelle (" + (int)request.getHumiditeActuelle() +
                "%) insuffisante pour " + culture.getTypeCulture() +
                " (seuil min: " + (int)seuilMin + "%). Durée recommandée : " +
                culture.getDureeArrosage() + " minutes.");

        if (meteo != null && meteo.getTemperature() > 30) {
            response.setConseil("🌡️ Arrosez de préférence le matin ou le soir pour éviter l'évaporation.");
        } else {
            response.setConseil("Arrosage recommandé maintenant.");
        }

        sauvegarderDecision(request, response);
        return response;
    }

    private void sauvegarderDecision(AnalyseRequest request, AnalyseResponse response) {
        DecisionHistorique decision = new DecisionHistorique();
        decision.setUserId(request.getUserId());
        decision.setTypeCulture(request.getTypeCulture());
        decision.setHumidite(request.getHumiditeActuelle());
        decision.setAction(response.getAction());
        decision.setObservation(response.getObservation());
        decision.setDuree(response.getDureeRecommandee());
        decision.setPluiePrevue(response.isPluiePrevue());
        decision.setTemperature(response.getTemperature());
        decision.setDateDecision(new Date());
        decisionHistoriqueRepository.save(decision);
    }

    public void activerPompeManuel(SystemeArrosage systemeArrosage, String userId, boolean etat) {
        systemeArrosageStateService.updateSystemMode("MANUEL");
        systemeArrosageStateService.updatePumpState(etat, userId != null ? userId : "system");

        if (etat) {
            historiqueService.enregistrerArrosage(systemeArrosage, 0, 0.0f);
        }
    }

    public void activerModeAuto() {
        systemeArrosageStateService.updateSystemMode("AUTO");
    }

    public List<DecisionHistorique> getHistoriqueDecisions() {
        return decisionHistoriqueRepository.findTop20ByOrderByDateDecisionDesc();
    }
}