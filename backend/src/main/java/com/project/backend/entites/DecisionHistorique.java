package com.project.backend.entites;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "decision_historique")
public class DecisionHistorique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String userId;

    @Column(nullable = true)
    private String typeCulture;

    @Column(nullable = false)
    private float humidite;

    @Column(nullable = true)
    private String action;

    @Column(columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = true)
    private Integer duree;

    @Column(nullable = true)
    private Boolean pluiePrevue;

    @Column(nullable = true)
    private Float temperature;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date dateDecision;

    public DecisionHistorique() {
        this.dateDecision = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTypeCulture() {
        return typeCulture;
    }

    public void setTypeCulture(String typeCulture) {
        this.typeCulture = typeCulture;
    }

    public float getHumidite() {
        return humidite;
    }

    public void setHumidite(float humidite) {
        this.humidite = humidite;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public Integer getDuree() {
        return duree;
    }

    public void setDuree(Integer duree) {
        this.duree = duree;
    }

    public Boolean getPluiePrevue() {
        return pluiePrevue;
    }

    public void setPluiePrevue(Boolean pluiePrevue) {
        this.pluiePrevue = pluiePrevue;
    }

    public Float getTemperature() {
        return temperature;
    }

    public void setTemperature(Float temperature) {
        this.temperature = temperature;
    }

    public Date getDateDecision() {
        return dateDecision;
    }

    public void setDateDecision(Date dateDecision) {
        this.dateDecision = dateDecision;
    }
}
