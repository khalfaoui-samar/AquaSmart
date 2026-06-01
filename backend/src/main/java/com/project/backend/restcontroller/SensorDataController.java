package com.project.backend.restcontroller;

import com.project.backend.entites.SensorData;
import com.project.backend.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/sensors")
@CrossOrigin(origins = "*")
public class SensorDataController {

    @Autowired
    private SensorDataRepository sensorDataRepository;

    /**
     * Called by Flutter Frontend to get the latest sensor history for charts.
     */
    @GetMapping("/history")
    public ResponseEntity<List<SensorData>> getSensorHistory(@RequestParam(defaultValue = "50") int limit) {
        // Fetch top readings based on limit
        List<SensorData> history = limit <= 10 
            ? sensorDataRepository.findTop10ByOrderByTimestampDesc() 
            : sensorDataRepository.findTop50ByOrderByTimestampDesc();
        return ResponseEntity.ok(history);
    }

    /**
     * Called by Flutter Frontend to get the most recent reading for the dashboard.
     */
    @GetMapping("/latest")
    public ResponseEntity<SensorData> getLatestReading() {
        List<SensorData> history = sensorDataRepository.findTop10ByOrderByTimestampDesc();
        if (history.isEmpty()) {
            return ResponseEntity.noContent().build(); // Or send an empty new SensorData()
        }
        return ResponseEntity.ok(history.get(0));
    }
}
