package com.project.backend.entites;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "manual_watering_schedules")
public class ManualWateringSchedule {

    public enum Status {
        PENDING,
        RUNNING,
        DONE,
        CANCELLED,
        FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "plante_id", nullable = false)
    private Plante plante;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Column(nullable = false)
    private Integer amountMl;

    @Column(nullable = false)
    private Integer durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @Column
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime stopAt;

    @Column
    private LocalDateTime finishedAt;

    @Column
    private String previousMode;

    @Column(length = 1024)
    private String lastError;

    public ManualWateringSchedule() {
    }

    public ManualWateringSchedule(User user, Plante plante, LocalDateTime scheduledAt, Integer amountMl, Integer durationSeconds) {
        this.user = user;
        this.plante = plante;
        this.scheduledAt = scheduledAt;
        this.amountMl = amountMl;
        this.durationSeconds = durationSeconds;
        this.status = Status.PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Plante getPlante() {
        return plante;
    }

    public void setPlante(Plante plante) {
        this.plante = plante;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Integer getAmountMl() {
        return amountMl;
    }

    public void setAmountMl(Integer amountMl) {
        this.amountMl = amountMl;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getStopAt() {
        return stopAt;
    }

    public void setStopAt(LocalDateTime stopAt) {
        this.stopAt = stopAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public String getPreviousMode() {
        return previousMode;
    }

    public void setPreviousMode(String previousMode) {
        this.previousMode = previousMode;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}
