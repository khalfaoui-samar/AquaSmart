package com.project.backend.entites;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "plans_arrosage_acceptes")
public class PlanArrosageAccepte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "plante_id", nullable = false)
    private Plante plante;

    @ManyToOne
    @JoinColumn(name = "culture_id", nullable = false)
    private Culture culture;

    @Column(nullable = false)
    private String frequence;

    @Column(nullable = false)
    private int dureeMinutes;

    @Column(nullable = false)
    private float quantiteEau;

    @Column(nullable = false)
    private LocalDateTime dateAcceptation;

    @Column(nullable = false)
    private LocalDateTime prochainArrosage;

    @Column(nullable = false)
    private boolean actif;

    @Column(name = "jours_arrosage")
    private String joursArrosage; // Format: "1,3,5" pour lundi, mercredi, vendredi

    public PlanArrosageAccepte() {}

    public PlanArrosageAccepte(User user, Plante plante, Culture culture, String frequence, int dureeMinutes, float quantiteEau) {
        this.user = user;
        this.plante = plante;
        this.culture = culture;
        this.frequence = frequence;
        this.dureeMinutes = dureeMinutes;
        this.quantiteEau = quantiteEau;
        this.dateAcceptation = LocalDateTime.now();
        this.prochainArrosage = LocalDateTime.now().plusDays(1); // Premier arrosage demain
        this.actif = true;
        this.joursArrosage = calculateJoursArrosage(frequence);
    }

    private String calculateJoursArrosage(String frequence) {
        switch (frequence.toUpperCase()) {
            case "QUOTIDIEN":
                return "0,1,2,3,4,5,6"; // Tous les jours
            case "BIQUOTIDIEN":
                return "0,2,4,6"; // Lundi, Mercredi, Vendredi, Dimanche
            case "TRIQUOTIDIEN":
                return "0,3,6"; // Lundi, Jeudi, Dimanche
            default:
                return "0,1,2,3,4"; // Lundi au vendredi
        }
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Plante getPlante() { return plante; }
    public void setPlante(Plante plante) { this.plante = plante; }
    public Culture getCulture() { return culture; }
    public void setCulture(Culture culture) { this.culture = culture; }
    public String getFrequence() { return frequence; }
    public void setFrequence(String frequence) { this.frequence = frequence; }
    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public float getQuantiteEau() { return quantiteEau; }
    public void setQuantiteEau(float quantiteEau) { this.quantiteEau = quantiteEau; }
    public LocalDateTime getDateAcceptation() { return dateAcceptation; }
    public void setDateAcceptation(LocalDateTime dateAcceptation) { this.dateAcceptation = dateAcceptation; }
    public LocalDateTime getProchainArrosage() { return prochainArrosage; }
    public void setProchainArrosage(LocalDateTime prochainArrosage) { this.prochainArrosage = prochainArrosage; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public String getJoursArrosage() { return joursArrosage; }
    public void setJoursArrosage(String joursArrosage) { this.joursArrosage = joursArrosage; }

    public void calculerProchainArrosage() {
        if (this.prochainArrosage == null) {
            this.prochainArrosage = LocalDateTime.now();
        }
        
        switch (this.frequence.toUpperCase()) {
            case "QUOTIDIEN":
                this.prochainArrosage = this.prochainArrosage.plusDays(1);
                break;
            case "BIQUOTIDIEN":
                this.prochainArrosage = this.prochainArrosage.plusDays(2);
                break;
            case "TRIQUOTIDIEN":
                this.prochainArrosage = this.prochainArrosage.plusDays(3);
                break;
            default:
                this.prochainArrosage = this.prochainArrosage.plusDays(1);
        }
    }
}
