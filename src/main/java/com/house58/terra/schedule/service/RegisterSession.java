package com.house58.terra.schedule.service;

import com.house58.terra.common.security.CurrentUserService;
import com.house58.terra.contract.dao.ContractRepository;
import com.house58.terra.contract.entity.Contract;
import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.schedule.dao.SessionRepository;
import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.schedule.dto.ClinicalEncounterDTO;
import com.house58.terra.schedule.dto.SessionDTO;
import com.house58.terra.schedule.entity.Session;
import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.enumm.SessionIdEnum;
import com.house58.terra.therapy.dao.TherapyRepository;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RegisterSession {

    private final PatientRepository patientRepository;
    private final SessionRepository sessionRepository;
    private final SheduleRepository sheduleRepository;
    private final TherapyRepository therapyRepository;
    private final TherapistRepository therapistRepository;
    private final ContractRepository contractRepository;
    private final CurrentUserService currentUserService;


    public RegisterSession(PatientRepository patientRepository,
                           SessionRepository sessionRepository,
                           SheduleRepository sheduleRepository,
                           TherapyRepository therapyRepository,
                           TherapistRepository therapistRepository,
                           ContractRepository contractRepository,
                           CurrentUserService currentUserService) {
        this.patientRepository = patientRepository;
        this.sessionRepository = sessionRepository;
        this.sheduleRepository = sheduleRepository;
        this.therapyRepository = therapyRepository;
        this.therapistRepository = therapistRepository;
        this.contractRepository = contractRepository;
        this.currentUserService = currentUserService;

    }



    public Session registerSession(ClinicalEncounterDTO clinicalEncounterDTO, Jwt jwt){

        SShedule shedule1 = this.sheduleRepository.findById(UUID.fromString(clinicalEncounterDTO.sscheduleId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sessao não registrada"));

        if(shedule1.getContract() == null || !shedule1.getContract().getStatus()){
            throw new RuntimeException("Contrato inativo ou inexistente");
        }
        Therapist therapist = shedule1.getTherapist();

        boolean otherTeam = false;
        boolean idAmin = this.currentUserService.isAdmin();

        if(!idAmin){
            // Só terapeutas registram evolução clínica. O terapeuta do agendamento pode registrar;
            // outro terapeuta só pode se também atender o mesmo contrato (fica identificado na descrição).
            Therapist loggedTherapist = this.currentUserService.requireCurrentTherapist();

            if(loggedTherapist.getActive() == null || !loggedTherapist.getActive()){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Terapeuta inativo");
            }

            if(therapist == null || !loggedTherapist.getId().equals(therapist.getId())){
                if(!this.sheduleRepository.existsByContractAndTherapist(shedule1.getContract().getId(), loggedTherapist.getId())){
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Terapeuta sem vínculo com este paciente");
                }
                therapist = loggedTherapist;
                otherTeam = true;
            }
        }

        Contract contract = this.contractRepository.getById(shedule1.getContract().getId());
        Session session = new Session();
        session.setShedule(shedule1);
        if(idAmin){
            session.setDescription(this.currentUserService.auditName()+ "(INTERNO): " +clinicalEncounterDTO.description());
        }else{
            session.setDescription((otherTeam ? Objects.toString(therapist.getName(), "").toUpperCase()+": " : "") + clinicalEncounterDTO.description());
        }

        session.setUser(this.currentUserService.auditName());

        session.setDate( clinicalEncounterDTO.date() != null ? clinicalEncounterDTO.date() : this.getDateBySessionEnum(shedule1.getSessionIdEnum()));
        session.setCreatedAt(Timestamp.from(Instant.now()));
        session.setUpdatedAt(Timestamp.from(Instant.now()));

        return this.sessionRepository.save(session);

    }

    private static final Map<String, DayOfWeek> DAYS_OF_WEEK = new HashMap<>();
    static {
        DAYS_OF_WEEK.put("SEG", DayOfWeek.MONDAY);
        DAYS_OF_WEEK.put("TER", DayOfWeek.TUESDAY);
        DAYS_OF_WEEK.put("QUA", DayOfWeek.WEDNESDAY);
        DAYS_OF_WEEK.put("QUI", DayOfWeek.THURSDAY);
        DAYS_OF_WEEK.put("SEX", DayOfWeek.FRIDAY);
        DAYS_OF_WEEK.put("SAB", DayOfWeek.SATURDAY);
        DAYS_OF_WEEK.put("DOM", DayOfWeek.SUNDAY);
    }

    private Timestamp getDateBySessionEnum(SessionIdEnum sessionIdEnum){


        String[] weekDayHour = sessionIdEnum.getValue().split("_");
        String week = weekDayHour[0];
        String hourStr = weekDayHour[1];
        DayOfWeek dayOfWeek = DAYS_OF_WEEK.get(week.toUpperCase());
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Dia da semana inválido: " + dayOfWeek);
        }

        // 3. Transforma "1300" em um objeto LocalTime (13:00)
        int hour = Integer.parseInt(hourStr.substring(0, 2));
        int minute = Integer.parseInt(hourStr.substring(2, 4));
        LocalTime localTime = LocalTime.of(hour, minute);

        // 4. Pega o momento atual com o fuso horário do sistema
        ZonedDateTime now = ZonedDateTime.now(ZoneId.systemDefault());

        // 5. Ajusta a data para a próxima ocorrência daquele dia da semana (ou hoje, se for o caso)
        ZonedDateTime dateTime = now.with(TemporalAdjusters.nextOrSame(dayOfWeek))
                .with(localTime)
                .withSecond(0)
                .withNano(0);

        return new Timestamp(dateTime.toInstant().toEpochMilli());
    }

    public List<Session> getSessions(){
        return this.sessionRepository.findAll();
    }

    public List<Session> getSessionsByContract(Contract contract){
        return this.sessionRepository.getSessionByContract(contract);
    }

    public List<SessionDTO> getByContract(String contractId) {
        Contract contract = this.contractRepository.getById(UUID.fromString(contractId));

        if(null == contract)
            throw new RuntimeException("Contrato não encontrado");

        return this.sessionRepository.getSessionDTOByContract(contract);
    }

    public List<String> getRealmRolesDoUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return List.of(); // Retorna vazio se não houver usuário autenticado
        }

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role.startsWith("ROLE_")) // Convenção padrão do Spring
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());
    }


    public String getUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario não autenticado");
        }
        return authentication.getPrincipal().toString();
    }

}
