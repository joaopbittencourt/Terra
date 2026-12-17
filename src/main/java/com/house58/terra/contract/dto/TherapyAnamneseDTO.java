package com.house58.terra.contract.dto;


import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.entity.Therapist;

import java.sql.Timestamp;

public class TherapyAnamneseDTO {
    private Therapy therapy;
    private Therapist therapist;
    private Timestamp data;


    public Therapy getTherapy() {
        return therapy;
    }

    public void setTherapy(Therapy therapy) {
        this.therapy = therapy;
    }

    public Timestamp getData() {
        return data;
    }

    public void setData(Timestamp data) {
        this.data = data;
    }

    public Therapist getTherapist() {
        return therapist;
    }

    public void setTherapist(Therapist therapist) {
        this.therapist = therapist;
    }
}
