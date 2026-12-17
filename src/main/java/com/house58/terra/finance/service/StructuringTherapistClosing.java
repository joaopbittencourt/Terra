package com.house58.terra.finance.service;

import com.house58.terra.contract.entity.Contract;
import com.house58.terra.finance.dao.TherapistMonthlyClosingRepository;
import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.healthinsurance.dao.TherapyPlanCostRepository;
import com.house58.terra.healthinsurance.entity.TherapyPlanCost;
import com.house58.terra.schedule.dao.SessionRepository;
import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.entity.Session;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class StructuringTherapistClosing {
    private final TherapistMonthlyClosingRepository therapistMonthlyClosingRepository;
    private final SessionRepository sessionRepository;
    private final TherapyPlanCostRepository therapyPlanCostRepository;
    private final TherapistRepository therapistRepository;
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    public StructuringTherapistClosing(
            TherapistMonthlyClosingRepository therapistMonthlyClosingRepository,
            SessionRepository sessionRepository,
            TherapyPlanCostRepository therapyPlanCostRepository,
            TherapistRepository therapistRepository){
        this.therapistMonthlyClosingRepository = therapistMonthlyClosingRepository;
        this.sessionRepository = sessionRepository;
        this.therapyPlanCostRepository = therapyPlanCostRepository;
        this.therapistRepository = therapistRepository;
    }

    public TherapistMonthlyClosing saveClosing(Therapist therapist){
        return this.therapistMonthlyClosingRepository.save(this.makeClosing(therapist));
    }

    public TherapistMonthlyClosing makeClosing(Therapist th){

        Therapist therapist = this.therapistRepository.getById(th.getId());

        if(therapist == null){
            throw new RuntimeException("Terapeuta não encontrado");
        }

        List<TherapyPlanCost> therapyPlanCostList = this.therapyPlanCostRepository.findActive();

        List<TherapistMonthlyClosing> lastedTmcList = this.therapistMonthlyClosingRepository.findLast(therapist);
        TherapistMonthlyClosing lastedTmc = lastedTmcList.getFirst();
        Timestamp initial = !lastedTmcList.isEmpty() ? lastedTmc.getFinalPeriod(): therapist.getCreatedAt();

        TherapistMonthlyClosing tmc = new TherapistMonthlyClosing();
        tmc.setInitialPeriod(initial);
        tmc.setFinalizedAt(Timestamp.from(Instant.now()));
        tmc.setTherapist(therapist);
        tmc.setUser(this.getUsuarioAtual());
        tmc.setCreatedAt(Timestamp.from(Instant.now()));
        tmc.setSessionList(this.sessionRepository.getSessionByThepistClosing(therapist, tmc.getInitialPeriod(), tmc.getFinalPeriod()));

        switch (therapist.getContractType()){
            case fixed -> {
                tmc.setValue(therapist.getRemuneration());
            }
            case percentage -> {
                List<SShedule> sSheduleList = tmc.getSessionList().stream().map(Session::getShedule).toList();
                List<Contract> particularContract = new ArrayList<Contract>();
                BigDecimal value = new BigDecimal(0);
                for(SShedule s : sSheduleList){
                    if(s.getContract().getHealthInsurance() != null){
                        TherapyPlanCost therapyPlanCost = therapyPlanCostList.stream().filter(
                                tpcl ->
                                        tpcl.getHealthInsurance() != null &&
                                                tpcl.getTherapy() == s.getTherapy() &&
                                                tpcl.getHealthInsurance() == s.getContract().getHealthInsurance()).toList().getFirst();
                        value.add(
                                BigDecimal.valueOf(
                                        therapist.getPercentage().intValue()
                                ).multiply(therapyPlanCost.getCost()).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP));
                    }else{
                        value.add(
                                BigDecimal.valueOf(
                                        therapist.getPercentage().intValue()
                                ).multiply(s.getContract().getValue().divide(BigDecimal.valueOf(s.getContract().getTherapyLists().size())))
                                        .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP));
                    }
                }
                tmc.setValue(value);
            }
            case value -> {
                tmc.setValue(therapist.getRemuneration().multiply(BigDecimal.valueOf(tmc.getSessionList().size())));
            }
            default -> throw new IllegalStateException("Unexpected value: " + therapist.getContractType());
        }
        return tmc;
    }

    public String getUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario não autenticado");
        }
        return authentication.getPrincipal().toString();
    }
}
