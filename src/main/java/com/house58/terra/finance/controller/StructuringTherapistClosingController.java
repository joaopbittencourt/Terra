package com.house58.terra.finance.controller;

import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.finance.service.StructuringTherapistClosing;
import com.house58.terra.user.entity.Therapist;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/closing")
public class StructuringTherapistClosingController {

    private final StructuringTherapistClosing structuringTherapistClosing;

    StructuringTherapistClosingController(StructuringTherapistClosing structuringTherapistClosing){
        this.structuringTherapistClosing = structuringTherapistClosing;
    }

    @GetMapping("/therapist/{therapistId}")
    private TherapistMonthlyClosing getTherapistMonthlyClosing(@PathVariable UUID therapistId){
        Therapist therapist = new Therapist();
        therapist.setId(therapistId);
        return this.structuringTherapistClosing.makeClosing(therapist);
    }

    @GetMapping("/therapist/{therapistId}/closes")
    private TherapistMonthlyClosing saveTherapistMonthlyClosing(@PathVariable UUID therapistId){
        Therapist therapist = new Therapist();
        therapist.setId(therapistId);
        return this.structuringTherapistClosing.saveClosing(therapist);
    }

}
