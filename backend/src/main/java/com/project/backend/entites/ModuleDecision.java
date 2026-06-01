package com.project.backend.entites;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "diagnostics")
public class ModuleDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date dateDiagnostic;

    @Column(length = 1000)
    private String observation;

    @Column(length = 2000)
    private String rapport;          // JSON string avec données analysées

    @ManyToOne
    @JoinColumn(name = "systeme_arrosage_id")
    private SystemeArrosage systemeArrosage; // Système concerné

    @ManyToOne
    @JoinColumn(name = "culture_id")
    private Culture culture;         // Culture analysée

    @Column(nullable = false)
    private String decision;          // ARROSER, ATTENDRE, AJUSTER_SEUIL, etc.

    public ModuleDecision() {
        this.dateDiagnostic = new Date();
    }

    public void analyserDonnees() {}
    public void proposerPlanning() {}
    public void validerPlanning() {}
    public void ajusterSelonMeteo() {}
    public String genererRapportJson() { return this.rapport; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getDateDiagnostic() { return dateDiagnostic; }
    public void setDateDiagnostic(Date dateDiagnostic) { this.dateDiagnostic = dateDiagnostic; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public String getRapport() { return rapport; }
    public void setRapport(String rapport) { this.rapport = rapport; }
    public SystemeArrosage getSystemeArrosage() { return systemeArrosage; }
    public void setSystemeArrosage(SystemeArrosage systemeArrosage) { this.systemeArrosage = systemeArrosage; }
    public Culture getCulture() { return culture; }
    public void setCulture(Culture culture) { this.culture = culture; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
}