package com.house58.terra.healthinsurance.dao;

import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import com.house58.terra.healthinsurance.entity.TherapyPlanCost;
import com.house58.terra.user.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TherapyPlanCostRepository extends JpaRepository<TherapyPlanCost, UUID> {
    @Query("SELECT u FROM TherapyPlanCost u WHERE status = true")
    List<TherapyPlanCost> findActive();
}
