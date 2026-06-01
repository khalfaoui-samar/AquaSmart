package com.project.backend.entites;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "systemes_arrosage")
public class SystemeArrosage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String idSysteme;

    @ManyToOne
    @JoinColumn(name = "culture_id")
    private Culture culture;             // Culture configurée

    @Column(nullable = false)
    private float seuilHumidite;         // Seuil déclenchement (%)

    @Column(nullable = false)
    private String modeActif;            // "AUTO" ou "MANUEL"

    @Column(nullable = false)
    private boolean pompeActive;         // État actuel de la pompe

    @OneToMany(mappedBy = "systemeArrosage", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HistoriqueArrosage> historiques;

    public SystemeArrosage() {}

    public void declencherArrosage() { this.modeActif = "ACTIF"; }
    public void arretArrosage() { this.modeActif = "ARRETE"; }
    public void verifierHumidite() {}
    public void activerModuleManuel() { this.modeActif = "MANUEL"; }
    public void configurerSeuil(float seuil) { this.seuilHumidite = seuil; }
    public void switchMode() {
        this.modeActif = "MANUEL".equals(this.modeActif) ? "AUTO" : "MANUEL";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIdSysteme() { return idSysteme; }
    public void setIdSysteme(String idSysteme) { this.idSysteme = idSysteme; }
    public Culture getCulture() { return culture; }
    public void setCulture(Culture culture) { this.culture = culture; }
    public float getSeuilHumidite() { return seuilHumidite; }
    public void setSeuilHumidite(float seuilHumidite) { this.seuilHumidite = seuilHumidite; }
    public String getModeActif() { return modeActif; }
    public void setModeActif(String modeActif) { this.modeActif = modeActif; }
    public boolean isPompeActive() { return pompeActive; }
    public void setPompeActive(boolean pompeActive) { this.pompeActive = pompeActive; }
    public List<HistoriqueArrosage> getHistoriques() { return historiques; }
    public void setHistoriques(List<HistoriqueArrosage> historiques) { this.historiques = historiques; }
}