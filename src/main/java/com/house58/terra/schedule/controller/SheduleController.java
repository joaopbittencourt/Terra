package com.house58.terra.schedule.controller;

import com.house58.terra.contract.dto.MonthlyContractDTO;
import com.house58.terra.contract.entity.Contract;
import com.house58.terra.contract.entity.MonthlyContract;
import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.schedule.dto.DataTherapyPatienteDTO;
import com.house58.terra.schedule.dto.ScheduleDTO;
import com.house58.terra.schedule.dto.ScheduleReallocationDTO;
import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.service.RegisterShedule;
import com.house58.terra.schedule.service.StartShedule;
import org.jetbrains.annotations.NotNull;
import com.house58.terra.common.security.CurrentUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@RestController 
@RequestMapping("/schedule")
public class SheduleController {
    private final SheduleRepository sheduleRepository;
    private final StartShedule startShedule;
    private final RegisterShedule registerShedule;
    private final CurrentUserService currentUserService;
    private static final int MAX_SCHEDULES_PER_REQUEST = 100;
    public SheduleController(
            SheduleRepository sheduleRepository,
            StartShedule startShedule,
            RegisterShedule registerShedule,
            CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
        this.sheduleRepository = sheduleRepository;
        this.startShedule =  startShedule;
        this.registerShedule = registerShedule;
    }

    @PostMapping(value = "register-schedule/{contractId}", consumes = "application/json")
    public List<SShedule> registerShedule(
            @PathVariable String contractId,
            @RequestBody List<DataTherapyPatienteDTO> dataTherapyPatienteDTOList){
        this.currentUserService.checkContractAccess(UUID.fromString(contractId));
        if (dataTherapyPatienteDTOList == null || dataTherapyPatienteDTOList.size() > MAX_SCHEDULES_PER_REQUEST) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe entre 1 e " + MAX_SCHEDULES_PER_REQUEST + " agendamentos por requisição");
        }
        return this.registerShedule.register(contractId, dataTherapyPatienteDTOList);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINASSISTANT', 'RECEPCIONIST')")
    @GetMapping("/active")
    public List<SShedule> getSSchedule(@AuthenticationPrincipal Jwt jwt){
        return this.registerShedule.getActiveSchedule();
        //return this.sheduleRepository.findAll();
    }
    @PreAuthorize("hasRole('TERAPIST')")
    @GetMapping("/active-terapist")
    public List<SShedule> getSScheduleByTerapist(@AuthenticationPrincipal Jwt jwt){
        return this.registerShedule.getActiveScheduleByTerapist(this.currentUserService.requireCurrentTherapist().getId());
    }

    @GetMapping("/active-terapist/{therapistId}")
    public List<SShedule> getSScheduleByTerapist(@PathVariable String therapistId){
        UUID id = UUID.fromString(therapistId);
        this.currentUserService.checkTherapistAccess(id);
        return this.registerShedule.getActiveScheduleByTerapist(id);
    }

    @GetMapping("/contract/{contractId}/peer-therapist")
    public List<ScheduleDTO> getSSchedulePeerThearapist(@PathVariable String contractId){
        this.currentUserService.checkContractAccess(UUID.fromString(contractId));
        return this.registerShedule.getScheduleOrientedPeerTherapist(contractId);
    }

    @PostMapping("/reallocate")
    public SShedule reallocationSchedule(@RequestBody ScheduleReallocationDTO scheduleReallocationDTO){
        this.currentUserService.checkScheduleAccess(scheduleReallocationDTO.getScheduleId());
        return this.registerShedule.reallocationSchedule(scheduleReallocationDTO);
    }

    @DeleteMapping("/cancel/{scheduleId}")
    public SShedule reallocationSchedule(@PathVariable String scheduleId){
        this.currentUserService.checkScheduleAccess(UUID.fromString(scheduleId));
        return this.registerShedule.cancelSchedule(scheduleId);
    }

    @GetMapping("/contract/{contractId}")
    public List<SShedule> getSScheduleAll(@PathVariable String contractId){
        this.currentUserService.checkContractAccess(UUID.fromString(contractId));
        return this.registerShedule.getByContract(contractId);
    }

    @GetMapping("/contract/{contractId}/suspended")
    public List<SShedule> getSScheduleSuspended(@PathVariable String contractId){
        this.currentUserService.checkContractAccess(UUID.fromString(contractId));
        return this.registerShedule.getSuspendedSchedule(contractId);
    }

/*
    @PostMapping("/init-shedule")
    public SShedule initShedule(@RequestBody SShedule shedule){
        return this.startShedule.initSession(shedule.getContract().getPatient(), shedule.getSessionIdEnum(), shedule.getContract());
    }
*/
}
