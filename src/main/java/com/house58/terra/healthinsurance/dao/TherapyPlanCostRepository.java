package com.house58.terra.healthinsurance.dao;

import com.house58.terra.healthinsurance.entity.TherapyPlanCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TherapyPlanCostRepository extends JpaRepository<TherapyPlanCost, UUID> {
    @Query("SELECT u FROM TherapyPlanCost u WHERE status = true")
    List<TherapyPlanCost> findActive();
}
