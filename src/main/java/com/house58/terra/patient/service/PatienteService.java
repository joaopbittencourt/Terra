package com.house58.terra.patient.service;

import com.house58.terra.common.security.CurrentUserService;
import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.patient.entity.Patient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class PatienteService {

    private final PatientRepository patientRepository;
    private final CurrentUserService currentUserService;
    public PatienteService(PatientRepository patientRepository, CurrentUserService currentUserService) {
        this.patientRepository = patientRepository;
        this.currentUserService = currentUserService;
    }

    public List<Patient> findPatientForTherapist(UUID therapistId) {
        return patientRepository.findPatientByTherapist(therapistId);
    }

    /**
     * Cria (sem id) ou atualiza (com id) um paciente copiando apenas os campos cadastrais.
     * Contratos, id e data de criação nunca vêm do corpo da requisição.
     * Antes, com id, o registro existente era regravado sem mudanças; sem id, a chamada falhava.
     */
    public Patient savePatient(Patient patient){
        Date now = new Date();
        if (patient.getId() == null) {
            Patient created = new Patient(patient);
            created.setContracts(null);
            created.setCreaded(now);
            created.setUpdated(now);
            if (created.getStatus() == null) created.setStatus(true);
            return this.patientRepository.save(created);
        }

        this.currentUserService.checkPatientAccess(patient.getId());
        Patient entity = this.patientRepository.findById(patient.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
        entity.setFirstName(patient.getFirstName());
        entity.setLastName(patient.getLastName());
        entity.setEmail(patient.getEmail());
        entity.setGuardians(patient.getGuardians());
        entity.setBirthDay(patient.getBirthDay());
        entity.setPhoneNumber(patient.getPhoneNumber());
        entity.setGender(patient.getGender());
        entity.setDocument(patient.getDocument());
        entity.setRegisterPlan(patient.getRegisterPlan());
        entity.setAgreement(patient.getAgreement());
        entity.setAllergy(patient.getAllergy());
        entity.setObservations(patient.getObservations());
        if (patient.getStatus() != null) entity.setStatus(patient.getStatus());
        entity.setUpdated(now);
        return this.patientRepository.save(entity);
    }
}
