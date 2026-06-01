package com.project.backend.entites;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "device_state")
public class DeviceState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Boolean isAutomaticMode; // True for Auto, False for Manual

    @Column(nullable = false)
    private Boolean isPumpOn; // True if Pump is currently running

    @Column(nullable = false)
    private Boolean pumpActionConfirmed; // True if user confirmed pump action in Auto Mode

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    public DeviceState() {
        this.isAutomaticMode = true; // Default to Auto
        this.isPumpOn = false;
        this.pumpActionConfirmed = false;
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsAutomaticMode() {
        return isAutomaticMode;
    }

    public void setIsAutomaticMode(Boolean automaticMode) {
        isAutomaticMode = automaticMode;
    }

    public Boolean getIsPumpOn() {
        return isPumpOn;
    }

    public void setIsPumpOn(Boolean pumpOn) {
        isPumpOn = pumpOn;
    }

    public Boolean getPumpActionConfirmed() {
        return pumpActionConfirmed;
    }

    public void setPumpActionConfirmed(Boolean pumpActionConfirmed) {
        this.pumpActionConfirmed = pumpActionConfirmed;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
