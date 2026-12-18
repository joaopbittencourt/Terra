package com.house58.terra.patient.service;

import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.patient.entity.Patient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatienteService {

    private final PatientRepository patientRepository;
    public PatienteService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> findPatientForTherapist(UUID therapistId) {
        return patientRepository.findPatientByTherapist(therapistId);
    }

    public Patient savePatient(Patient patient){
        Patient patient1Entity = this.patientRepository.getById(patient.getId());

        if(null == patient1Entity)
            patient1Entity = new Patient(patient);


        return this.patientRepository.save(patient1Entity);
    }
}
