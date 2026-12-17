package com.house58.terra.schedule.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.house58.terra.common.entity.AbstractAuditingEntity;
import com.house58.terra.contract.entity.Contract;
import com.house58.terra.schedule.enumm.ScheduleStatusEnum;
import com.house58.terra.schedule.enumm.SessionIdEnum;

import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.entity.Therapist;
import jakarta.persistence.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

//Agenda
@Entity
@Table(name = "shedule")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SShedule extends AbstractAuditingEntity implements Serializable {
    @Id
    @GeneratedValue(strategy =  GenerationType.UUID)
    private UUID id;
    private SessionIdEnum sessionIdEnum;

    @ManyToOne
    @JoinColumn(name = "therapy_id")
    private Therapy therapy;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "therapist_id")
    private Therapist therapist;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "contract_id")
    @JsonIgnoreProperties("shedules")
    private Contract contract;

    @OneToMany(mappedBy = "shedule")
    @JsonIgnore
    private List<Session> sessionList;

    private Boolean isAnamnesis;

    private Timestamp createdAt;

    private Timestamp updatedAt;

    private ScheduleStatusEnum scheduleStatusEnum;

    public SShedule() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public SessionIdEnum getSessionIdEnum() {
        return sessionIdEnum;
    }

    public void setSessionIdEnum(SessionIdEnum sessionIdEnum) {
        this.sessionIdEnum = sessionIdEnum;
    }

    public Therapy getTherapy() {return therapy;}

    public void setTherapy(Therapy therapy) {this.therapy = therapy;}

    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp data) {
        this.createdAt = data;
    }

    public Boolean getAnamnesis() {
        return isAnamnesis;
    }

    public void setAnamnesis(Boolean anamnesis) {
        isAnamnesis = anamnesis;
    }

    public ScheduleStatusEnum getScheduleStatusEnum() {
        return scheduleStatusEnum;
    }

    public void setScheduleStatusEnum(ScheduleStatusEnum scheduleStatusEnum) {
        this.scheduleStatusEnum = scheduleStatusEnum;
    }

    public Therapist getTherapist() {
        return therapist;
    }

    public void setTherapist(Therapist therapist) {
        this.therapist = therapist;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<Session> getSessionList() {
        return sessionList;
    }

    public void setSessionList(List<Session> sessionList) {
        this.sessionList = sessionList;
    }
}
