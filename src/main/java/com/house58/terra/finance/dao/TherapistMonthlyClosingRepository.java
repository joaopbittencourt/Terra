package com.house58.terra.finance.dao;

import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.user.entity.Therapist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@EnableJpaRepositories
public interface TherapistMonthlyClosingRepository extends JpaRepository<TherapistMonthlyClosing, UUID> {
    @Query("SELECT u FROM TherapistMonthlyClosing u WHERE u.therapist = :therapist ORDER BY id DESC LIMIT 1")
    List<TherapistMonthlyClosing> findLast(@Param("therapist") Therapist therapist);
}
