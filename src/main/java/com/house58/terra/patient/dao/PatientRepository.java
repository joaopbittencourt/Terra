package com.house58.terra.patient.dao;

import com.house58.terra.patient.entity.Patient;
import com.house58.terra.schedule.entity.SShedule;
import com.house58.terra.schedule.enumm.SessionIdEnum;
import com.house58.terra.user.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    @Query("SELECT p FROM Patient p " +
            "INNER JOIN Contract c ON c.patient.id = p.id  " +
            "INNER JOIN SShedule s ON s.contract.id = c.id  " +
            "WHERE s.therapist.email like  CONCAT('%',:therapist,'%') ")
    List<Patient> findPatientByTherapist(@Param("therapist") String therapist);
}
