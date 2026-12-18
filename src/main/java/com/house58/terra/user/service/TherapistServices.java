package com.house58.terra.user.service;

import com.house58.terra.common.security.CurrentUserService;
import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.schedule.enumm.ScheduleStatusEnum;
import com.house58.terra.therapy.dao.TherapyRepository;
import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class TherapistServices {
    private  final TherapistRepository therapistRepository;
    private final SheduleRepository sheduleRepository;
    private final TherapyRepository therapyRepository;
    private final CurrentUserService currentUserService;

    public TherapistServices(TherapistRepository therapistRepository, SheduleRepository sheduleRepository, TherapyRepository therapyRepository,
                             CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
        this.therapistRepository = therapistRepository;
        this.sheduleRepository = sheduleRepository;
        this.therapyRepository = therapyRepository;
    }

    public Therapist save(Therapist therapist) throws Exception {
        Optional<Therapist> t;
        Therapist therapistNow;
        Therapist existing = null;
         if(null != therapist.getId() ){
            t =  this.therapistRepository.findById(therapist.getId());
            if(!t.isPresent())
                throw new Exception("Terapeuta não encontrado");
            therapistNow = t.get();
            existing = therapistNow;
            List<String> l = new ArrayList<>();
            l.addAll(List.of(therapistNow.getSession().split(",")));
            List<String> negativeSession = l.stream().filter(s -> {
                return !therapist.getSessionsId().contains(s);
            }).toList();

            if(!negativeSession.isEmpty()) {

                //VERIFICAR se tem paciente agendado, caso tenha modificar isso e colocar uma lista no paciente onde informa o horario
                //this.sheduleRepository.
                this.sheduleRepository.removeSchedulesByTeam(therapist, negativeSession, ScheduleStatusEnum.SUSPENDEDTHERAPHY);
            }
            therapistNow = therapist;

        }else{


            therapistNow = therapist;
        }

        therapistNow.setSession(String.join(",", therapist.getSessionsId()));
        therapistNow.setTherapies(therapist.getTherapies());
        therapistNow.setContractType(therapist.getContractType());
        therapistNow.setRemuneration(therapist.getRemuneration());
        therapistNow.setEmail(therapist.getEmail());
        therapistNow.setLastModify(Timestamp.from(Instant.now()));

        // Dados de remuneração e vínculo com o Keycloak só podem ser alterados por ADMIN.
        if (!this.currentUserService.isAdmin()) {
            therapistNow.setRemuneration(existing != null ? existing.getRemuneration() : null);
            therapistNow.setPercentage(existing != null ? existing.getPercentage() : null);
            therapistNow.setContractType(existing != null ? existing.getContractType() : null);
            therapistNow.setBillingMode(existing != null ? existing.getBillingMode() : null);
            therapistNow.setKeycloakId(existing != null ? existing.getKeycloakId() : null);
        }
        return this.therapistRepository.save(therapistNow);
    }

    public List<Therapist> findAll(){

        List<Therapist> therapists = this.therapistRepository.findAll();
        List<Therapist> teamsDTO = new ArrayList<Therapist>();
        for (Therapist t : therapists){
            if(null != t.getSession())
                t.setSessionsId(List.of(t.getSession().split(",")));
            teamsDTO.add(t);
        }
        return teamsDTO;
    }

    public List<Therapist> findAllByTherapy(Therapy therapy){
        Therapy t = this.therapyRepository.getById(therapy.getId());
        if(t == null)
            throw new RuntimeException("Terapia invalida");
        return this.therapistRepository.findTeamByTherapy(t);
    }
}
