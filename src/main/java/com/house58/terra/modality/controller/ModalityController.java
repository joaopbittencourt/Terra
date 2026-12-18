package com.house58.terra.modality.controller;


import com.house58.terra.modality.dao.ModalityRepository;
import com.house58.terra.modality.entity.Modality;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/modality")
public class ModalityController {
    private final ModalityRepository modalityRepository;

    public ModalityController(ModalityRepository modalityRepository) {
        this.modalityRepository = modalityRepository;
    }
    @PostMapping("/save-modality")
    public Modality save(@RequestBody Modality modality){
        return this.modalityRepository.save(modality);
    }

    @GetMapping
    public List<Modality> findAll(){
        return this.modalityRepository.findAll();
    }

    @DeleteMapping("/delete-modality/{id}")
    public Modality delete(@PathVariable UUID id){
        Modality modality = this.modalityRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Modalidade não encontrada"));
        modality.setStatus(false);
        return this.modalityRepository.save(modality);
    }
}
