package com.project.backend.entites;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;              // Destinataire

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private String type;            // ARROSAGE, ALERTE, INFO, etc.

    @Column(nullable = false)
    private boolean lu;             // État de lecture

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date dateEnvoi;

    public Notification() {}

    public Notification(User user, String message, String type, Date dateEnvoi) {
        this.user = user;
        this.message = message;
        this.type = type;
        this.lu = false;
        this.dateEnvoi = dateEnvoi;
    }

    public void envoyer() {}
    public void lire() {}
    public void recevoirNotification() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isLu() { return lu; }
    public void setLu(boolean lu) { this.lu = lu; }
    public Date getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(Date dateEnvoi) { this.dateEnvoi = dateEnvoi; }
}