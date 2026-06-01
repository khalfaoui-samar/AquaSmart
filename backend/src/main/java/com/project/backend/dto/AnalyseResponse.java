package com.project.backend.dto;

public class AnalyseResponse {
    private String action;          // "ARROSER" ou "NE_PAS_ARROSER"
    private String observation;     // explication lisible
    private int    dureeRecommandee; // minutes
    private String frequence;       // QUOTIDIEN etc.
    private float  humiditeActuelle;
    private float  seuilMin;
    private float  seuilMax;
    private boolean pluiePrevue;
    private float  temperature;
    private String conseil;         // conseil supplémentaire

    public AnalyseResponse() {}

    // Getters & Setters
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public int getDureeRecommandee() { return dureeRecommandee; }
    public void setDureeRecommandee(int dureeRecommandee) { this.dureeRecommandee = dureeRecommandee; }
    public String getFrequence() { return frequence; }
    public void setFrequence(String frequence) { this.frequence = frequence; }
    public float getHumiditeActuelle() { return humiditeActuelle; }
    public void setHumiditeActuelle(float humiditeActuelle) { this.humiditeActuelle = humiditeActuelle; }
    public float getSeuilMin() { return seuilMin; }
    public void setSeuilMin(float seuilMin) { this.seuilMin = seuilMin; }
    public float getSeuilMax() { return seuilMax; }
    public void setSeuilMax(float seuilMax) { this.seuilMax = seuilMax; }
    public boolean isPluiePrevue() { return pluiePrevue; }
    public void setPluiePrevue(boolean pluiePrevue) { this.pluiePrevue = pluiePrevue; }
    public float getTemperature() { return temperature; }
    public void setTemperature(float temperature) { this.temperature = temperature; }
    public String getConseil() { return conseil; }
    public void setConseil(String conseil) { this.conseil = conseil; }
}