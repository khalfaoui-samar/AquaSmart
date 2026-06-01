package com.project.backend.dto;

public class AnalyseRequest {
    private String typeCulture;   // "tomate", "blé", etc.
    private float  humiditeActuelle; // % lu par le capteur ESP32
    private float  niveauEau;     // % niveau réservoir
    private String localisation;  // "Tunis", "Bizerte", etc.
    private String userId;        // UID Firebase de l'utilisateur

    public AnalyseRequest() {}

    public String getTypeCulture() { return typeCulture; }
    public void setTypeCulture(String typeCulture) { this.typeCulture = typeCulture; }
    public float getHumiditeActuelle() { return humiditeActuelle; }
    public void setHumiditeActuelle(float humiditeActuelle) { this.humiditeActuelle = humiditeActuelle; }
    public float getNiveauEau() { return niveauEau; }
    public void setNiveauEau(float niveauEau) { this.niveauEau = niveauEau; }
    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}