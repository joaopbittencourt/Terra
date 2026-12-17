package com.house58.terra.user.dao;

import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.entity.Therapist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@EnableJpaRepositories
public interface TherapistRepository extends JpaRepository<Therapist, UUID> {

    @Query("SELECT u FROM Therapist u WHERE u.email like CONCAT('%',:therapist,'%') ORDER BY u.id LIMIT 1")
    Therapist findTeamByEmail(@Param("therapist") String therapist);

    @Query("SELECT u from Therapist u WHERE :therapy MEMBER OF u.therapies ")
    List<Therapist> findTeamByTherapy(@Param("therapy") Therapy therapy);
}
