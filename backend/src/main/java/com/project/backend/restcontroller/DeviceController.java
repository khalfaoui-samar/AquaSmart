package com.project.backend.restcontroller;

import com.project.backend.entites.DeviceState;
import com.project.backend.entites.SensorData;
import com.project.backend.repository.DeviceStateRepository;
import com.project.backend.repository.SensorDataRepository;
import com.project.backend.service.IrrigationLogicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/device")
@CrossOrigin(origins = "*") // Allow Flutter app to connect
public class DeviceController {

    @Autowired
    private DeviceStateRepository deviceStateRepository;

    @Autowired
    private SensorDataRepository sensorDataRepository;

    @Autowired
    private IrrigationLogicService irrigationLogicService;

    /**
     * Called by ESP32 to send live sensor data.
     */
    @PostMapping("/data")
    public ResponseEntity<?> receiveSensorData(@RequestBody Map<String, Object> payload) {
        try {
            Float distance = Float.valueOf(payload.get("distance").toString());
            Integer moisture = Integer.valueOf(payload.get("moisture").toString());
            // @Deprecated gas is ignored (removed gas sensor)

            // 1. Save historical data
            SensorData data = new SensorData(distance, moisture);
            sensorDataRepository.save(data);

            // 2. Process logic (Alerts, Rain, Auto mode control) - passing 0 for gasLevel compatibility
            irrigationLogicService.processSensorData(distance, moisture, 0);

            // 3. Inform ESP32 what the pump state SHOULD be
            DeviceState state = irrigationLogicService.getDeviceState();
            Map<String, Boolean> response = new HashMap<>();
            response.put("pumpOn", state.getIsPumpOn());
            response.put("isAuto", state.getIsAutomaticMode());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error parsing sensor data: " + e.getMessage());
        }
    }

    /**
     * Called by Flutter Frontend to get current device state (Auto/Manual, Pump
     * On/Off)
     */
    @GetMapping("/state")
    public ResponseEntity<DeviceState> getDeviceState() {
        return ResponseEntity.ok(irrigationLogicService.getDeviceState());
    }

    /**
     * Called by Flutter Frontend to update the device state.
     */
    @PutMapping("/state")
    public ResponseEntity<DeviceState> updateDeviceState(@RequestBody Map<String, Boolean> updates) {
        DeviceState state = irrigationLogicService.getDeviceState();

        if (updates.containsKey("isAutomaticMode")) {
            state.setIsAutomaticMode(updates.get("isAutomaticMode"));
        }
        if (updates.containsKey("isPumpOn")) {
            // Manual turning on/off
            state.setIsPumpOn(updates.get("isPumpOn"));
        }
        if (updates.containsKey("pumpActionConfirmed")) {
            // User confirming the auto-watering notification
            state.setPumpActionConfirmed(updates.get("pumpActionConfirmed"));
        }

        state.setLastUpdated(LocalDateTime.now());
        DeviceState saved = deviceStateRepository.save(state);
        return ResponseEntity.ok(saved);
    }
}
