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
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController 
@RequestMapping("/schedule")
public class SheduleController {
    private final SheduleRepository sheduleRepository;
    private final StartShedule startShedule;
    private final RegisterShedule registerShedule;
    public SheduleController(
            SheduleRepository sheduleRepository,
            StartShedule startShedule,
            RegisterShedule registerShedule) {
        this.sheduleRepository = sheduleRepository;
        this.startShedule =  startShedule;
        this.registerShedule = registerShedule;
    }

    @PostMapping("register-schedule/{contractId}")
    @Consumes(MediaType.APPLICATION_JSON)
    private List<SShedule> registerShedule(
            @PathVariable String contractId,
            @RequestBody List<DataTherapyPatienteDTO> dataTherapyPatienteDTOList){
        return this.registerShedule.register(contractId, dataTherapyPatienteDTOList);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINASSISTANT', 'RECEPSIONIST')")
    @GetMapping("/active")
    private List<SShedule> getSSchedule(@AuthenticationPrincipal Jwt jwt){
        return this.registerShedule.getActiveSchedule();
        //return this.sheduleRepository.findAll();
    }
    @PreAuthorize("hasRole('ADMIN', 'ADMINASSISTANT', 'RECEPSIONIST', 'TERAPIST')")
    @GetMapping("/active-terapist")
    private List<SShedule> getSScheduleByTerapist(@AuthenticationPrincipal Jwt jwt){

        return this.registerShedule.getActiveScheduleByTerapist(jwt);
    }

    @GetMapping("/active-terapist/{therapistId}")
    private List<SShedule> getSScheduleByTerapist(@PathVariable String therapistId){

        return this.registerShedule.getActiveScheduleByTerapist(therapistId);
    }

    @GetMapping("/contract/{contractId}/peer-therapist")
    private List<ScheduleDTO> getSSchedulePeerThearapist(@PathVariable String contractId){
        return this.registerShedule.getScheduleOrientedPeerTherapist(contractId);
    }

    @PostMapping("/reallocate")
    private SShedule reallocationSchedule(@RequestBody ScheduleReallocationDTO scheduleReallocationDTO){
        return this.registerShedule.reallocationSchedule(scheduleReallocationDTO);
    }

    @DeleteMapping("/cancel/{scheduleId}")
    private SShedule reallocationSchedule(@PathVariable String scheduleId){
        return this.registerShedule.cancelSchedule(scheduleId);
    }

    @GetMapping("/contract/{contractId}")
    private List<SShedule> getSScheduleAll(@PathVariable String contractId){
        return this.registerShedule.getByContract(contractId);
    }

    @GetMapping("/contract/{contractId}/suspended")
    private List<SShedule> getSScheduleSuspended(@PathVariable String contractId){
        return this.registerShedule.getSuspendedSchedule(contractId);
    }

/*
    @PostMapping("/init-shedule")
    private SShedule initShedule(@RequestBody SShedule shedule){
        return this.startShedule.initSession(shedule.getContract().getPatient(), shedule.getSessionIdEnum(), shedule.getContract());
    }
*/
}
