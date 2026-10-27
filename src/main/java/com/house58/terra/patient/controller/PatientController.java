package com.house58.terra.patient.controller;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.patient.entity.Patient;
import com.house58.terra.patient.service.PatienteService;
import com.house58.terra.patient.service.RegisterPatient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Parameter;
import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/patient")
public class PatientController {
    private RegisterPatient registerPatient;
    private PatienteService patienteService;
    private final PatientRepository patientRepository;
    PatientController(RegisterPatient registerPatient, PatientRepository patientRepository, PatienteService patienteService){
        this.registerPatient = registerPatient;
        this.patientRepository = patientRepository;
        this.patienteService = patienteService;
    }

    @PostMapping("/save-patient")
    private Patient register(@RequestBody Patient patient){
        return patientRepository.save(patient);
    }

    @GetMapping
    private List<Patient> findAll(){
        return this.patientRepository.findAll();
    }

    @GetMapping("/patient-terapist")
    private List<Patient> findByTerapist(@AuthenticationPrincipal Jwt jwt){
        return this.patienteService.findPatientForTherapist(jwt);
    }

    @DeleteMapping("/delete-patient")
    private Patient remove(@RequestBody Patient patient){
        patient.setStatus(false);
        return this.patientRepository.save(patient);
    }

    @GetMapping("/{patientId}")
    private Patient findById(@PathVariable UUID patientId){
        System.out.println(patientId);
        return this.patientRepository.getById(patientId);
    }



}
