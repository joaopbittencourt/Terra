package com.house58.terra.healthinsurance.controller;

import com.house58.terra.healthinsurance.dao.HealthInsuranceRepository;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/healthinsurance")
public class HealthInsuranceController {
    private final HealthInsuranceRepository healthInsuranceRepository ;

    public HealthInsuranceController(HealthInsuranceRepository healthInsuranceRepository) {
        this.healthInsuranceRepository = healthInsuranceRepository;
    }
    @PostMapping("/save-healthinsurance")
    public HealthInsurance save(@RequestBody HealthInsurance healthInsurance){
        return this.healthInsuranceRepository.save(healthInsurance);
    }

    @GetMapping
    public List<HealthInsurance> findAll(){
        return this.healthInsuranceRepository.findAll();
    }

    @DeleteMapping("/delete-healthinsurance/{id}")
    public HealthInsurance delete(@PathVariable UUID id){
        HealthInsurance healthInsurance = this.healthInsuranceRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plano não encontrado"));
        healthInsurance.setStatus(false);
        return this.healthInsuranceRepository.save(healthInsurance);
    }
}
