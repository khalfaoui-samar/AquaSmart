package com.project.backend.service;

import com.project.backend.entites.SensorData;
import com.project.backend.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SensorDataService {

    @Autowired
    private SensorDataRepository sensorDataRepository;

    public SensorData createSensorData(SensorData sensorData) {
        return sensorDataRepository.save(sensorData);
    }

    public List<SensorData> getAllSensorData() {
        return sensorDataRepository.findAll();
    }

    public Optional<SensorData> getSensorDataById(Long id) {
        return sensorDataRepository.findById(id);
    }

    public SensorData getLatestSensorData() {
        return sensorDataRepository.findTopByOrderByTimestampDesc();
    }

    public List<SensorData> getSensorDataByDateRange(LocalDateTime debut, LocalDateTime fin) {
        return sensorDataRepository.findByTimestampBetween(debut, fin);
    }

    public List<SensorData> getRecentSensorData(int limit) {
        return sensorDataRepository.findTop50ByOrderByTimestampDesc();
    }

    public SensorData updateSensorData(Long id, SensorData details) {
        SensorData sensorData = sensorDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Données capteur non trouvées"));

        sensorData.setDistance(details.getDistance());
        sensorData.setSoilMoisture(details.getSoilMoisture());
        sensorData.setTimestamp(details.getTimestamp());

        return sensorDataRepository.save(sensorData);
    }

    public void deleteSensorData(Long id) {
        SensorData sensorData = sensorDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Données capteur non trouvées"));
        sensorDataRepository.delete(sensorData);
    }

    public float calculateAverageHumidity(int hours) {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime debut = fin.minusHours(hours);
        List<SensorData> data = sensorDataRepository.findByTimestampBetween(debut, fin);

        if (data.isEmpty()) {
            return 0f;
        }

        float sum = 0;
        for (SensorData d : data) {
            sum += d.getSoilMoisture();
        }
        return sum / data.size();
    }

    public float calculateAverageSoilMoisture(int hours) {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime debut = fin.minusHours(hours);
        List<SensorData> data = sensorDataRepository.findByTimestampBetween(debut, fin);

        if (data.isEmpty()) {
            return 0f;
        }

        float sum = 0;
        for (SensorData d : data) {
            sum += d.getSoilMoisture();
        }
        return sum / data.size();
    }
}
