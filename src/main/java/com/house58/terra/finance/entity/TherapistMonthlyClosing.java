package com.house58.terra.finance.entity;

import com.house58.terra.schedule.entity.Session;
import com.house58.terra.user.entity.Therapist;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;


@Entity
public class TherapistMonthlyClosing implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private BigDecimal value;
    private String description;
    @OneToMany(fetch = FetchType.LAZY)
    private List<Session> sessionList;
    @ManyToOne(fetch = FetchType.LAZY)
    private Therapist therapist;
    private MovementOutput movementOutput;
    @Column(name="user_str")
    private String user;
    private Timestamp initialPeriod;
    private Timestamp finalPeriod;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp finalizedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Session> getSessionList() {
        return sessionList;
    }

    public void setSessionList(List<Session> sessionList) {
        this.sessionList = sessionList;
    }

    public Therapist getTherapist() {
        return therapist;
    }

    public void setTherapist(Therapist therapist) {
        this.therapist = therapist;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Timestamp getInitialPeriod() {
        return initialPeriod;
    }

    public void setInitialPeriod(Timestamp initialPeriod) {
        this.initialPeriod = initialPeriod;
    }

    public Timestamp getFinalPeriod() {
        return finalPeriod;
    }

    public void setFinalPeriod(Timestamp finalPeriod) {
        this.finalPeriod = finalPeriod;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Timestamp getFinalizedAt() {
        return finalizedAt;
    }

    public void setFinalizedAt(Timestamp finalizedAt) {
        this.finalizedAt = finalizedAt;
    }

    public MovementOutput getMovementOutput() {
        return movementOutput;
    }

    public void setMovementOutput(MovementOutput movementOutput) {
        this.movementOutput = movementOutput;
    }
}
