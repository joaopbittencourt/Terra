package com.house58.terra.schedule.controller;

import com.house58.terra.schedule.dto.ClinicalEncounterDTO;
import com.house58.terra.schedule.dto.SessionDTO;
import com.house58.terra.schedule.entity.Session;
import com.house58.terra.schedule.service.RegisterSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController 
@RequestMapping("/session")
public class SessionController  {
    private final RegisterSession registerSession;
    public SessionController(RegisterSession registerSession ) {
        this.registerSession = registerSession;
    }
    /*
    @PostMapping
    private Session save(@RequestBody Session session){
        return this.sessionRepository.save(session);
    }
    */
    @PostMapping("/registerSession")
    private Session registerSession(
            @RequestBody ClinicalEncounterDTO clinicalEncounterDTO,
            @AuthenticationPrincipal Jwt jwt){
        return this.registerSession.registerSession(clinicalEncounterDTO, jwt);
    }
/*
    @DeleteMapping("/delete-session")
    private Session delete(@RequestBody Session session){
        session.setStatus(false);
        return this.sessionRepository.save(session);
    }
*/

    @GetMapping("/contract/{contractId}")
    private List<SessionDTO> getSScheduleAll(@PathVariable String contractId){
        return this.registerSession.getByContract(contractId);
    }
}
