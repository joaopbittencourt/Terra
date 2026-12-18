package com.house58.terra.therapy.controller;


import com.house58.terra.therapy.dao.TherapyRepository;
import com.house58.terra.therapy.entity.Therapy;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/therapy")
public class TherapyController {
    private final TherapyRepository therapyRepository;

    public TherapyController(TherapyRepository therapyRepository) {
        this.therapyRepository = therapyRepository;
    }

    @GetMapping()
    public List<Therapy> get(){
        return this.therapyRepository.findAll();
    }

    @PostMapping("/save-therapy")
    public Therapy save(@RequestBody Therapy therapy){
        return this.therapyRepository.save(therapy);
    }

    // Exclusão lógica pelo id: o corpo da requisição não é mais gravado no banco
    @DeleteMapping("/delete-therapy/{id}")
    public Therapy delete(@PathVariable UUID id){
        Therapy therapy = this.therapyRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapia não encontrada"));
        therapy.setActive(false);
        return this.therapyRepository.save(therapy);
    }
}
