package com.project.backend.service;

import com.project.backend.entites.DonneesMeteo;
import com.project.backend.repository.DonneesMeteoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Date;

@Service
public class WeatherService {

    @Autowired
    private DonneesMeteoRepository donneesMeteoRepository;

    // API gratuite OpenWeatherMap
    private static final String API_KEY = "73a4ac7179b5c95028a7b76766bc107f";

    public DonneesMeteo getMeteoActuelle(String localisation) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" +
                    localisation + "&appid=" + API_KEY + "&units=metric";

            String response = restTemplate.getForObject(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);

            DonneesMeteo meteo = new DonneesMeteo();
            meteo.setTemperature(root.path("main").path("temp").floatValue());
            meteo.setHumiditeAir(root.path("main").path("humidity").floatValue());
            meteo.setDatePrevision(new Date());

            // Vérifier si pluie prévue
            String condition = root.path("weather").get(0).path("main").asText();
            meteo.setPluiePrevue(condition.equalsIgnoreCase("Rain") ||
                    condition.equalsIgnoreCase("Drizzle") ||
                    condition.equalsIgnoreCase("Thunderstorm"));

            // SAUVEGARDE EN BASE DE DONNÉES
            return donneesMeteoRepository.save(meteo);

        } catch (Exception e) {
            System.err.println("❌ Erreur météo: " + e.getMessage());
            // Retourner météo par défaut si API échoue
            DonneesMeteo defaut = new DonneesMeteo();
            defaut.setTemperature(25.0f);
            defaut.setHumiditeAir(50.0f);
            defaut.setPluiePrevue(false);
            defaut.setDatePrevision(new Date());
            return defaut;
        }
    }
}