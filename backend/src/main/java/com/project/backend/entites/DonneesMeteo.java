package com.project.backend.entites;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "donnees_meteo")
public class DonneesMeteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private float temperature;

    @Column(nullable = false)
    private float humiditeAir;

    @Column(nullable = false)
    private boolean pluiePrevue;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date datePrevision;

    public DonneesMeteo() {}

    public void recupererDonnees() {}
    public DonneesMeteo getMeteoActuelle() { return this; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public float getTemperature() { return temperature; }
    public void setTemperature(float temperature) { this.temperature = temperature; }
    public float getHumiditeAir() { return humiditeAir; }
    public void setHumiditeAir(float humiditeAir) { this.humiditeAir = humiditeAir; }
    public boolean isPluiePrevue() { return pluiePrevue; }
    public void setPluiePrevue(boolean pluiePrevue) { this.pluiePrevue = pluiePrevue; }
    public Date getDatePrevision() { return datePrevision; }
    public void setDatePrevision(Date datePrevision) { this.datePrevision = datePrevision; }
}