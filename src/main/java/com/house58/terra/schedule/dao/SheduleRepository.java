package com.house58.terra.schedule.dao;

import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.enumm.ScheduleStatusEnum;
import com.house58.terra.schedule.enumm.SessionIdEnum;
import com.house58.terra.user.entity.Therapist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
@EnableJpaRepositories
public interface SheduleRepository extends JpaRepository<SShedule, UUID> {
        // JPQL (Java Persistence Query Language) query
    @Query("SELECT u FROM SShedule u WHERE u.therapist = %:therapist% and u.sessionIdEnum in (%:session%) and scheduleStatusEnum= %:Active% ")
    List<SShedule> findSheduleByTherapistSessionIdEnum(@Param("therapist") Therapist therapist, @Param("session") List<SessionIdEnum> session, @Param("Active") ScheduleStatusEnum scheduleStatusEnum);
    @Query("SELECT u FROM SShedule u WHERE u.therapist = :therapist ")
    List<SShedule> findSheduleByTherapist(@Param("therapist") Therapist therapist );

    @Query("SELECT u FROM SShedule u WHERE u.scheduleStatusEnum = %:Active%  ")
    List<SShedule> findSheduleActive(@Param("Active") ScheduleStatusEnum scheduleStatusEnum);

    @Query("SELECT u FROM SShedule u WHERE u.scheduleStatusEnum != %:Status%  ")
    List<SShedule> findSheduleNotStatus(@Param("Status") ScheduleStatusEnum scheduleStatusEnum);

    // Comparação exata: LIKE '%x%' fazia "ana" casar com "mariana@..." e expunha agenda de outro terapeuta
    @Query("SELECT u FROM SShedule u  WHERE u.scheduleStatusEnum = :Active AND u.therapist.id = :therapistId ")
    List<SShedule> findSheduleActiveByTerapistId(@Param("therapistId") UUID therapistId, @Param("Active") ScheduleStatusEnum scheduleStatusEnum);

    @Query("SELECT COUNT(s) > 0 FROM SShedule s WHERE s.contract.id = :contractId AND s.therapist.id = :therapistId")
    boolean existsByContractAndTherapist(@Param("contractId") UUID contractId, @Param("therapistId") UUID therapistId);

    @Query("SELECT COUNT(s) > 0 FROM SShedule s WHERE s.contract.patient.id = :patientId AND s.therapist.id = :therapistId")
    boolean existsByPatientAndTherapist(@Param("patientId") UUID patientId, @Param("therapistId") UUID therapistId);

    @Query("SELECT u FROM SShedule u  WHERE u.scheduleStatusEnum = %:Active% AND u.therapist = :therapist  ")
    List<SShedule> findSheduleActiveByTerapist(@Param("therapist") Therapist therapist, @Param("Active") ScheduleStatusEnum scheduleStatusEnum);


    @Query("SELECT u FROM SShedule u WHERE u.contract = %:contract% and u.therapy = %:therapy% and u.sessionIdEnum = %:session% ")
    SShedule findSheduleBySessionIdEnum(@Param("contract") UUID contractId, @Param("therapy") UUID therapyId, @Param("session") String session);

    @Query("SELECT u FROM SShedule u  WHERE u.contract.id = %:contract% ")
    List<SShedule> getByContract(@Param("contract") UUID contract);

    @Query("SELECT u FROM SShedule u  WHERE u.contract.id = %:contract% AND u.scheduleStatusEnum= %:Active% ")
    List<SShedule> getByContractSheduleActive(@Param("contract") UUID contract, @Param("Active") ScheduleStatusEnum scheduleStatusEnum);


    @Query("SELECT u FROM SShedule u  WHERE u.contract.id = %:contract% AND u.scheduleStatusEnum = %:SUSPENDEDTHERAPHY% ")
    List<SShedule> getByContractSheduleSuspendedByTherapist(@Param("contract") UUID contract, @Param("SUSPENDEDTHERAPHY") ScheduleStatusEnum scheduleStatusEnum);

    @Modifying
    @Transactional
    @Query("UPDATE SShedule u SET u.scheduleStatusEnum = %:SUSPENDEDTHERAPHY% WHERE u.sessionIdEnum in (%:sessionIdEnumList%) and u.therapist = %:therapist% ")
    void removeSchedulesByTeam(@Param("therapist") Therapist therapist, @Param("sessionIdEnumList") List<String> sessionIdEnumList, @Param("SUSPENDEDTHERAPHY") ScheduleStatusEnum scheduleStatusEnum);
}
