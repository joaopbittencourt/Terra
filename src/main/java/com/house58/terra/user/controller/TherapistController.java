package com.house58.terra.user.controller;

import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import com.house58.terra.user.service.TherapistServices;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/team")
public class TherapistController {
    private final TherapistRepository therapistRepository;
    private final TherapistServices therapistServices;

    public TherapistController(TherapistRepository therapistRepository, TherapistServices therapistServices) {
        this.therapistRepository = therapistRepository;
        this.therapistServices = therapistServices;
    }

    @GetMapping()
    private List<Therapist> finmdAll(){
        return this.therapistServices.findAll();
    }

    @GetMapping("/therapy/{therapyId}")
    private  List<Therapist> findAllByTherapy(@PathVariable UUID therapyId){
        Therapy t = new Therapy();
        t.setId(therapyId);
        return this.therapistServices.findAllByTherapy(t);
    }

    @PostMapping("/save-team")
    private Therapist save(@RequestBody Therapist therapist) throws Exception {
        return this.therapistServices.save(therapist);
    }

    @DeleteMapping("/delete-team")
    private Therapist delete(@RequestBody Therapist therapist){
        //team.setStatus(false);
        return this.therapistRepository.save(therapist);
    }

}
