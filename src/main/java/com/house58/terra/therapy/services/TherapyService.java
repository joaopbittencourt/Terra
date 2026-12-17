package com.house58.terra.therapy.services;

import com.house58.terra.therapy.dao.TherapyRepository;
import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TherapyService {
    private TherapistRepository therapistRepository;
    private TherapyRepository therapyRepository;

    public TherapyService(TherapistRepository therapistRepository, TherapyRepository therapyRepository) {
        this.therapistRepository = therapistRepository;
        this.therapyRepository = therapyRepository;
    }

    public List<Therapy> findAll(){
        List<Therapy> therapies = this.therapyRepository.findAll();
       // therapies.stream().map(therapy -> therapy.setTherapists(new ArrayList<Therapy>()));
        return this.therapyRepository.findAll();
    }

    public Therapist register(Therapy therapy, Therapist therapist){
        Set<Therapy> listTherapy = new HashSet<Therapy>();

        listTherapy.add(this.therapyRepository.getById(therapy.getId()));
        Therapist therapistC = this.therapistRepository.getById(therapist.getId());
        therapistC.setTherapies(listTherapy);
        return this.therapistRepository.save(therapistC);
    }
}
