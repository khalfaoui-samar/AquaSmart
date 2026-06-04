package com.project.backend.entites;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "historiques_arrosage")
public class HistoriqueArrosage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "systeme_arrosage_id", nullable = false)
    private SystemeArrosage systemeArrosage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User user;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date dateArrosage;

    @Column(nullable = false)
    private int duree;                 // minutes

    @Column(nullable = false)
    private float volume;              // litres

    @Column(nullable = false)
    private String statut;             // "TERMINE", "ECHOUE", "ANNULE"

    public HistoriqueArrosage() {
        this.statut = "TERMINE"; // Par défaut
    }

    public HistoriqueArrosage(SystemeArrosage systemeArrosage, Date dateArrosage, int duree, float volume) {
        this.systemeArrosage = systemeArrosage;
        this.dateArrosage = dateArrosage;
        this.duree = duree;
        this.volume = volume;
        this.statut = "TERMINE";
    }

    public HistoriqueArrosage(SystemeArrosage systemeArrosage, Date dateArrosage, int duree, float volume, String statut) {
        this.systemeArrosage = systemeArrosage;
        this.dateArrosage = dateArrosage;
        this.duree = duree;
        this.volume = volume;
        this.statut = statut;
    }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public HistoriqueArrosage getHistorique() { return this; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SystemeArrosage getSystemeArrosage() { return systemeArrosage; }
    public void setSystemeArrosage(SystemeArrosage systemeArrosage) { this.systemeArrosage = systemeArrosage; }
    public Date getDateArrosage() { return dateArrosage; }
    public void setDateArrosage(Date dateArrosage) { this.dateArrosage = dateArrosage; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public float getVolume() { return volume; }
    public void setVolume(float volume) { this.volume = volume; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}