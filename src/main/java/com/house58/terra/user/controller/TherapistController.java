package com.house58.terra.user.controller;

import com.house58.terra.common.security.CurrentUserService;
import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.dto.TherapistSummaryDTO;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import com.house58.terra.user.service.TherapistServices;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/team")
public class TherapistController {
    private final TherapistRepository therapistRepository;
    private final TherapistServices therapistServices;
    private final CurrentUserService currentUserService;

    public TherapistController(TherapistRepository therapistRepository, TherapistServices therapistServices,
                               CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
        this.therapistRepository = therapistRepository;
        this.therapistServices = therapistServices;
    }

    // ADMIN/ADMINASSISTANT recebem o cadastro completo; demais perfis, só o resumo
    @GetMapping()
    public List<?> finmdAll(){
        return restrict(this.therapistServices.findAll());
    }

    @GetMapping("/therapy/{therapyId}")
    public  List<?> findAllByTherapy(@PathVariable UUID therapyId){
        Therapy t = new Therapy();
        t.setId(therapyId);
        return restrict(this.therapistServices.findAllByTherapy(t));
    }

    private List<?> restrict(List<Therapist> therapists) {
        if (this.currentUserService.hasRole(CurrentUserService.ROLE_ADMIN)
                || this.currentUserService.hasRole(CurrentUserService.ROLE_ADMINASSISTANT)) {
            return therapists;
        }
        return therapists.stream().map(TherapistSummaryDTO::from).toList();
    }

    @PostMapping("/save-team")
    public Therapist save(@RequestBody Therapist therapist) throws Exception {
        return this.therapistServices.save(therapist);
    }

    @DeleteMapping("/delete-team/{id}")
    public Therapist delete(@PathVariable UUID id){
        Therapist therapist = this.therapistRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terapeuta não encontrado"));
        therapist.setActive(false);
        return this.therapistRepository.save(therapist);
    }

}
