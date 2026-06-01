package com.project.backend.service;

import com.project.backend.entites.DonneesMeteo;
import com.project.backend.repository.DonneesMeteoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DonneesMeteoService {

    @Autowired
    private DonneesMeteoRepository donneesMeteoRepository;

    public DonneesMeteo createDonneesMeteo(DonneesMeteo donneesMeteo) {
        return donneesMeteoRepository.save(donneesMeteo);
    }

    public List<DonneesMeteo> getAllDonneesMeteo() {
        return donneesMeteoRepository.findAll();
    }

    public Optional<DonneesMeteo> getDonneesMeteoById(Long id) {
        return donneesMeteoRepository.findById(id);
    }

    public DonneesMeteo getLatestDonneesMeteo() {
        return donneesMeteoRepository.findFirstByOrderByDatePrevisionDesc();
    }

    public List<DonneesMeteo> getDonneesMeteoByDateRange(Date debut, Date fin) {
        return donneesMeteoRepository.findByDatePrevisionBetween(debut, fin);
    }

    public List<DonneesMeteo> getRainForecast(boolean pluiePrevue) {
        return donneesMeteoRepository.findByPluiePrevue(pluiePrevue);
    }

    public List<DonneesMeteo> getHighTemperatures(float seuil) {
        return donneesMeteoRepository.findByTemperatureGreaterThan(seuil);
    }

    public List<DonneesMeteo> getHighHumidity(float seuil) {
        return donneesMeteoRepository.findByHumiditeAirGreaterThan(seuil);
    }

    public DonneesMeteo updateDonneesMeteo(Long id, DonneesMeteo details) {
        DonneesMeteo meteo = donneesMeteoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Données météo non trouvées"));

        meteo.setTemperature(details.getTemperature());
        meteo.setHumiditeAir(details.getHumiditeAir());
        meteo.setPluiePrevue(details.isPluiePrevue());
        meteo.setDatePrevision(details.getDatePrevision());

        return donneesMeteoRepository.save(meteo);
    }

    public void deleteDonneesMeteo(Long id) {
        DonneesMeteo meteo = donneesMeteoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Données météo non trouvées"));
        donneesMeteoRepository.delete(meteo);
    }

    public boolean isIrrigationRecommended() {
        DonneesMeteo latest = getLatestDonneesMeteo();
        if (latest == null) {
            return true;
        }
        // Ne pas irriger si pluie prévue ou humidité air > 80%
        return !latest.isPluiePrevue() && latest.getHumiditeAir() < 80;
    }

    public List<DonneesMeteo> getForecastForNextDays(int days) {
        Calendar cal = Calendar.getInstance();
        Date debut = cal.getTime();
        cal.add(Calendar.DAY_OF_YEAR, days);
        Date fin = cal.getTime();
        return donneesMeteoRepository.findByDatePrevisionBetween(debut, fin);
    }
}
