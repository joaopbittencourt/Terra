package com.house58.terra.schedule.service;

import com.house58.terra.contract.dao.ContractRepository;
import com.house58.terra.contract.dao.MonthlyContractRepository;
import com.house58.terra.contract.entity.Contract;
import com.house58.terra.contract.entity.MonthlyContract;
import com.house58.terra.contract.entity.TherapyList;
import com.house58.terra.contract.enumm.ContractStatus;
import com.house58.terra.patient.dao.PatientRepository;
import com.house58.terra.patient.entity.Patient;
import com.house58.terra.schedule.dao.SessionRepository;
import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.schedule.dto.DataTherapyPatienteDTO;
import com.house58.terra.schedule.dto.ScheduleDTO;
import com.house58.terra.schedule.dto.ScheduleReallocationDTO;
import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.enumm.ScheduleStatusEnum;
import com.house58.terra.schedule.enumm.SessionIdEnum;
import com.house58.terra.therapy.dao.TherapyRepository;
import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RegisterShedule {

    private final PatientRepository patientRepository;
    private final SessionRepository sessionRepository;
    private final SheduleRepository sheduleRepository;
    private final TherapyRepository therapyRepository;
    private final TherapistRepository therapistRepository;
    private final ContractRepository  contractRepository;
    private final MonthlyContractRepository monthlyContractRepository;

    public RegisterShedule(PatientRepository patientRepository,
                           SessionRepository sessionRepository,
                           SheduleRepository sheduleRepository,
                           TherapyRepository therapyRepository,
                           TherapistRepository therapistRepository,
                           ContractRepository contractRepository,
                           MonthlyContractRepository monthlyContractRepository) {
        this.patientRepository = patientRepository;
        this.sessionRepository = sessionRepository;
        this.sheduleRepository = sheduleRepository;
        this.therapyRepository = therapyRepository;
        this.therapistRepository = therapistRepository;
        this.contractRepository = contractRepository;
        this.monthlyContractRepository = monthlyContractRepository;
    }

    public List<SShedule> register(
            String contract,
            List<DataTherapyPatienteDTO>
            dataTherapyPatienteDTOList){
        Contract contract1 = this.contractRepository.getById(UUID.fromString(contract));


        Patient patient = contract1.getPatient();

        try {
            List<SShedule> sheduleList = new ArrayList<SShedule>();
            List<SShedule> sheduleListNow = this.sheduleRepository.getByContractSheduleActive(contract1.getId(), ScheduleStatusEnum.ACTIVE);
            List<SShedule> sheduleListNowFiltred = new ArrayList<>();
            List<Therapy> therapyList = new ArrayList<Therapy>();

            for(DataTherapyPatienteDTO dataTherapyPatienteDTO: dataTherapyPatienteDTOList){
                Therapist therapist = this.therapistRepository.getById(UUID.fromString(dataTherapyPatienteDTO.getTherapist()));
                Therapy therapy = this.therapyRepository.getById(UUID.fromString(dataTherapyPatienteDTO.getTherapy()));

                if(null != therapist.getSessionsId() && !therapist.getSessionsId().containsAll(dataTherapyPatienteDTO.getSessionArrayList())){
                    throw new RuntimeException("Sessoes informadas indisponivel para o terapeuta");
                }

                if(!this.checkScheduleAvailability(therapist,this.convertStringToEnum(dataTherapyPatienteDTO.getSessionArrayList()),contract1)){
                    throw new RuntimeException("Sessões ocupadas");
                }

                therapyList.add(therapy);



                sheduleList.addAll(
                        this.factoryListAllShedule(
                                contract1,
                                therapist,
                                therapy,
                                dataTherapyPatienteDTO.getSessionArrayList(),
                                sheduleListNowFiltred));

            }
            if(sheduleListNow.size() > 0){
                sheduleListNowFiltred.addAll(this.factoryListSheduleNegative(sheduleList, sheduleListNow));
                if(sheduleListNowFiltred.isEmpty()){
                    throw new RuntimeException("Lista antiga não filtrada");
                }
            }

            contract1.setTherapyLists(therapyList);
            contract1.getPatient().setStatus(true);
            contract1.setStatus(true);
           // MonthlyContract monthlyContract = this.factoryMonthlyContract(contract, monthlyContractDTO.getMonthlyValue(),monthlyContractDTO.getBillingDay(), therapyList.size());

            this.contractRepository.save(contract1);
            //this.monthlyContractRepository.save(monthlyContract);

            List<SShedule> list = this.sheduleRepository.saveAll(sheduleList) ;
            //List<SShedule> listNegative = new ArrayList<>();
            List<SShedule> listNegative = sheduleListNowFiltred.stream().map(s -> {
                s.setUpdatedAt(Timestamp.from(Instant.now()));
                s.setScheduleStatusEnum(ScheduleStatusEnum.CANCELLED);

                return s;
            }).toList();
            this.sheduleRepository.saveAll(listNegative);
            return  list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public List<SShedule> getSchedule(){
        return this.sheduleRepository.findSheduleActive(ScheduleStatusEnum.ACTIVE);
    }

    public  List<SShedule> getActiveSchedule(){
        return this.sheduleRepository.findSheduleNotStatus(ScheduleStatusEnum.CANCELLED);
    }

    public  List<SShedule> getSuspendedSchedule(String contractId){
        Contract c = this.contractRepository.getById(UUID.fromString(contractId));
        if (c != null) {
            return this.sheduleRepository.getByContractSheduleSuspendedByTherapist(c.getId(), ScheduleStatusEnum.SUSPENDEDTHERAPHY);
        }
        throw new RuntimeException("Contrato não encontrado");
    }

    public  List<SShedule> getActiveScheduleByTerapist(Jwt jwt){
        return this.sheduleRepository.findSheduleActiveByTerapist(jwt.getClaim("preferred_username").toString(), ScheduleStatusEnum.ACTIVE);
    }

    public  List<SShedule> getActiveScheduleByTerapist(String therapistId){
        Therapist therapist = this.therapistRepository.getById(UUID.fromString(therapistId));
        return this.sheduleRepository.findSheduleActiveByTerapist(therapist, ScheduleStatusEnum.ACTIVE);
    }

    public List<ScheduleDTO> getScheduleOrientedPeerTherapist(String contractId){

        //POR FAVOR CONSERTE ISSO POSTERIORMENTE
        Contract contract = this.contractRepository.getById(UUID.fromString(contractId));
        if(contract == null)
            throw new RuntimeException("Contrato não encontrado");

        List<SShedule> scheduleList = this.sheduleRepository.getByContract(contract.getId());
        List<ScheduleDTO> scheduleDTOList = new ArrayList<ScheduleDTO>();
        List<ScheduleDTO> scheduleDTOListAUX = new ArrayList<ScheduleDTO>();
        int indexOf;

        for(SShedule shedule : scheduleList) {
            if (shedule.getScheduleStatusEnum() == ScheduleStatusEnum.ACTIVE) {

                indexOf = -1;
                ScheduleDTO scheduleDTO = new ScheduleDTO();
                scheduleDTO.setTherapistId(shedule.getTherapist().getId());
                scheduleDTO.setTherapyId(shedule.getTherapy().getId());
                List<SessionIdEnum> sessionIdEnumList = new ArrayList<SessionIdEnum>();
                if (scheduleDTOListAUX.size() == 0) {
                    scheduleDTOListAUX.add(scheduleDTO);
                } else {
                    indexOf = scheduleDTOListAUX.indexOf(scheduleDTO);
                    if (indexOf != -1) {
                        sessionIdEnumList = scheduleDTO.getSessionIdEnumList();
                    } else {
                        scheduleDTOListAUX.add(scheduleDTO);
                    }
                }
                sessionIdEnumList.add(shedule.getSessionIdEnum());
                scheduleDTO.setSessionIdEnumList(sessionIdEnumList);
                if (indexOf != -1) {
                    scheduleDTOList.set(indexOf, scheduleDTO);
                } else {
                    scheduleDTOList.add(scheduleDTO);
                }
            }
        }

        return scheduleDTOList;
    }

    public SShedule reallocationSchedule(ScheduleReallocationDTO scheduleReallocationDTO){
        Therapy therapy = this.therapyRepository.getById(scheduleReallocationDTO.getTherapyId());
        Therapist therapist = this.therapistRepository.getById(scheduleReallocationDTO.getTherapistId());
        SShedule schedule = this.sheduleRepository.getById(scheduleReallocationDTO.getScheduleId());

        SShedule scheduleRealocate = new SShedule();
        scheduleRealocate.setContract(schedule.getContract());
        scheduleRealocate.setSessionIdEnum(scheduleReallocationDTO.getSessionIdEnum());
        scheduleRealocate.setTherapist(therapist);
        scheduleRealocate.setTherapy(therapy);
        scheduleRealocate.setCreatedAt(Timestamp.from(Instant.now()));
        scheduleRealocate.setScheduleStatusEnum(ScheduleStatusEnum.ACTIVE);
        scheduleRealocate.setAnamnesis(schedule.getAnamnesis());
        SShedule s = this.sheduleRepository.save(scheduleRealocate);

        if(s == null)
            throw new RuntimeException("Erro ao reagendar o sessão do "+schedule.getContract().getPatient().getFirstName());

        schedule.setScheduleStatusEnum(ScheduleStatusEnum.CANCELLED);
        schedule.setUpdatedAt(Timestamp.from(Instant.now()));
        this.sheduleRepository.save(schedule);

        return s;
    }

    public SShedule cancelSchedule(String scheduleId){
        SShedule s = this.sheduleRepository.getById(UUID.fromString(scheduleId));
        if(s == null)
            throw new RuntimeException("Agendamento não encontrado");

        if(s.getScheduleStatusEnum() == ScheduleStatusEnum.CANCELLED)
            throw new RuntimeException("Agendamento ja cancelado");

        s.setScheduleStatusEnum(ScheduleStatusEnum.CANCELLED);
        s.setUpdatedAt(Timestamp.from(Instant.now()));

        return this.sheduleRepository.save(s);
    }

    private Boolean checkScheduleAvailability(Therapist therapist, List<SessionIdEnum> sessionIdEnumList, Contract contract){
        List<SShedule> sheduleList = this.sheduleRepository.findSheduleByTherapistSessionIdEnum(therapist, sessionIdEnumList, ScheduleStatusEnum.ACTIVE);
        long scheduleCount = sheduleList.stream().filter(
                schedule -> schedule.getContract() != contract && sessionIdEnumList.contains(schedule.getSessionIdEnum())).count();

        return scheduleCount <= 0;
    }

    private MonthlyContract factoryMonthlyContract(Contract contract, BigDecimal monthlyValue, Integer billingDay, Integer weeklyFrequency){
        MonthlyContract monthlyContract =  new MonthlyContract();
        monthlyContract.setContract(contract);
        monthlyContract.setBillingDay(billingDay);
        monthlyContract.setStartDate(Timestamp.from(Instant.now()));
        monthlyContract.setStatus(ContractStatus.ACTIVE);
        monthlyContract.setMonthlyValue(monthlyValue);
        return monthlyContract;
    }

    private List<SShedule> factoryListAllShedule(Contract contract, Therapist therapist, Therapy therapy, List<String> sessionIdEnumList, List<SShedule> sheduleListNow){
        List<SShedule> sheduleList = new ArrayList<SShedule>();

        for(String sessionIdEnum :  sessionIdEnumList){
            sheduleList.add(this.factoryShedule(contract, therapy, therapist, SessionIdEnum.fromValue(sessionIdEnum)));
        }

        sheduleList.removeAll(sheduleListNow);

        return  sheduleList;
    }

    private List<SShedule> factoryListSheduleNegative(List<SShedule> sheduleListNew, List<SShedule> sheduleListNow) {

        return sheduleListNew.size() == 0  ? sheduleListNow : sheduleListNow.stream().filter(s -> {
            return sheduleListNew.stream().anyMatch((SShedule u) ->
                 s.getSessionIdEnum() != u.getSessionIdEnum()
            );
        }).toList();
    }

    private SShedule factoryShedule(Contract contract, Therapy therapy, Therapist therapist, SessionIdEnum sessionIdEnum){
        SShedule shedule = new SShedule();
        shedule.setContract(contract);
        shedule.setTherapy(therapy);
        shedule.setTherapist(therapist);
        shedule.setSessionIdEnum(sessionIdEnum);
        shedule.setScheduleStatusEnum(ScheduleStatusEnum.ACTIVE);
        shedule.setCreatedAt(Timestamp.from(Instant.now()));
        return shedule;
    }


    private List<UUID> returnIds(List<TherapyList> therapyLists){
        List<UUID> ids = new ArrayList<UUID>();
        for(TherapyList t : therapyLists){

            ids.add(t.getId());
        }
        return ids;
    }

    private List<SessionIdEnum> convertStringToEnum( List<String> sessionListString){
        List<SessionIdEnum> list = new ArrayList<>();

        for(String sessionString : sessionListString){
            list.add(SessionIdEnum.fromValue(sessionString));
        }

        return list;
    }

    public List<SShedule> getByContract(String contractId) {
        Contract contract = this.contractRepository.getById(UUID.fromString(contractId));

        if(null == contract) {
            throw new RuntimeException("Contrato não encontrado");
        }

        return this.sheduleRepository.getByContract(contract.getId());
    }
}
