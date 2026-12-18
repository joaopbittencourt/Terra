package com.house58.terra.schedule.controller;

import com.house58.terra.common.security.CurrentUserService;
import org.springframework.security.access.prepost.PreAuthorize;

import com.house58.terra.schedule.dto.ClinicalEncounterDTO;
import com.house58.terra.schedule.dto.SessionDTO;
import com.house58.terra.schedule.entity.Session;
import com.house58.terra.schedule.service.RegisterSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/session")
public class SessionController  {
    private final RegisterSession registerSession;
    private final CurrentUserService currentUserService;
    public SessionController(RegisterSession registerSession, CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
        this.registerSession = registerSession;
    }
    /*
    @PostMapping
    public Session save(@RequestBody Session session){
        return this.sessionRepository.save(session);
    }
    */
    @PreAuthorize("hasAnyRole('ADMIN', 'TERAPIST')")
    @PostMapping("/registerSession")
    public Session registerSession(
            @RequestBody ClinicalEncounterDTO clinicalEncounterDTO,
            @AuthenticationPrincipal Jwt jwt){
        return this.registerSession.registerSession(clinicalEncounterDTO, jwt);
    }
/*
    @DeleteMapping("/delete-session")
    public Session delete(@RequestBody Session session){
        session.setStatus(false);
        return this.sessionRepository.save(session);
    }
*/

    @GetMapping("/contract/{contractId}")
    public List<SessionDTO> getSScheduleAll(@PathVariable String contractId){
        this.currentUserService.checkContractAccess(UUID.fromString(contractId));
        return this.registerSession.getByContract(contractId);
    }
}
