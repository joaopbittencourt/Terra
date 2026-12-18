package com.house58.terra.patient.controller;

import com.house58.terra.common.security.CurrentUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.patient.entity.Patient;
import com.house58.terra.patient.service.PatienteService;
import com.house58.terra.patient.service.RegisterPatient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/patient")
public class PatientController {
    private RegisterPatient registerPatient;
    private PatienteService patienteService;
    private final PatientRepository patientRepository;
    private final CurrentUserService currentUserService;
    PatientController(RegisterPatient registerPatient, PatientRepository patientRepository, PatienteService patienteService,
                      CurrentUserService currentUserService){
        this.registerPatient = registerPatient;
        this.currentUserService = currentUserService;
        this.patientRepository = patientRepository;
        this.patienteService = patienteService;
    }

    @PostMapping("/save-patient")
    public Patient register(@RequestBody Patient patient){
        return patienteService.savePatient(patient);
    }

    // Lista completa só para perfis administrativos; terapeuta usa /patient-terapist
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINASSISTANT', 'RECEPCIONIST')")
    @GetMapping
    public List<Patient> findAll(){
        return this.patientRepository.findAll();
    }

    @GetMapping("/patient-terapist")
    public List<Patient> findByTerapist(@AuthenticationPrincipal Jwt jwt){
        return this.patienteService.findPatientForTherapist(this.currentUserService.requireCurrentTherapist().getId());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINASSISTANT', 'RECEPCIONIST')")
    @DeleteMapping("/delete-patient/{patientId}")
    public Patient remove(@PathVariable UUID patientId){
        Patient patient = this.patientRepository.findById(patientId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
        patient.setStatus(false);
        return this.patientRepository.save(patient);
    }

    @GetMapping("/{patientId}")
    public Patient findById(@PathVariable UUID patientId){
        this.currentUserService.checkPatientAccess(patientId);
        return this.patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));
    }



}
