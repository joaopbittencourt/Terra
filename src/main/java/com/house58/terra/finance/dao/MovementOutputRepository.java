package com.house58.terra.finance.dao;

import com.house58.terra.finance.entity.MovementInput;
import com.house58.terra.finance.entity.MovementOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@EnableJpaRepositories
public interface MovementOutputRepository extends JpaRepository<MovementOutput, UUID> {
    @Query("SELECT u FROM MovementOutput u WHERE u.createdAt BETWEEN :dateIn AND :dateFin")
    List<MovementOutput> getMovement(Timestamp dateIn, Timestamp dateFin );
}
