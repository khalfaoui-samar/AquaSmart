package com.project.backend.entites;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "systeme_arrosage_state")
public class SystemeArrosageState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deviceId = "default";

    @Column(nullable = false)
    private String modeActif = "AUTO"; // AUTO ou MANUEL

    @Column(nullable = false)
    private Boolean pompeActive = false;

    @Column
    private String dernierChangementPar;

    @Column
    private LocalDateTime dernierChangement;

    // Données des capteurs
    @Column
    private Double tauxHumidite;

    @Column
    private Double niveauEau;

    @Column
    private LocalDateTime derniereMesure;

    // Constructeur par défaut
    public SystemeArrosageState() {
        this.dernierChangement = LocalDateTime.now();
    }

    // Constructeur avec deviceId
    public SystemeArrosageState(String deviceId) {
        this.deviceId = deviceId;
        this.modeActif = "AUTO";
        this.pompeActive = false;
        this.dernierChangement = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getModeActif() {
        return modeActif;
    }

    public void setModeActif(String modeActif) {
        this.modeActif = modeActif;
    }

    public Boolean getPompeActive() {
        return pompeActive;
    }

    public void setPompeActive(Boolean pompeActive) {
        this.pompeActive = pompeActive;
    }

    public String getDernierChangementPar() {
        return dernierChangementPar;
    }

    public void setDernierChangementPar(String dernierChangementPar) {
        this.dernierChangementPar = dernierChangementPar;
    }

    public LocalDateTime getDernierChangement() {
        return dernierChangement;
    }

    public void setDernierChangement(LocalDateTime dernierChangement) {
        this.dernierChangement = dernierChangement;
    }

    public Double getTauxHumidite() {
        return tauxHumidite;
    }

    public void setTauxHumidite(Double tauxHumidite) {
        this.tauxHumidite = tauxHumidite;
    }

    public Double getNiveauEau() {
        return niveauEau;
    }

    public void setNiveauEau(Double niveauEau) {
        this.niveauEau = niveauEau;
    }

    public LocalDateTime getDerniereMesure() {
        return derniereMesure;
    }

    public void setDerniereMesure(LocalDateTime derniereMesure) {
        this.derniereMesure = derniereMesure;
    }

    @Override
    public String toString() {
        return "SystemeArrosageState{" +
                "id=" + id +
                ", deviceId='" + deviceId + '\'' +
                ", modeActif='" + modeActif + '\'' +
                ", pompeActive=" + pompeActive +
                ", tauxHumidite=" + tauxHumidite +
                ", niveauEau=" + niveauEau +
                '}';
    }
}
