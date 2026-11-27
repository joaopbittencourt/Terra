package com.house58.terra.finance.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.house58.terra.contract.entity.Contract;
import com.house58.terra.finance.enumm.CategoryRecebimentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;


@Entity
public class MovementInput extends FinancialFlow implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne
    private Contract contract;
    private CategoryRecebimentEnum categoryRecebimentEnum;
    private HealthInsurance healthInsurance;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }

    public CategoryRecebimentEnum getCategoryRecebimentEnum() {
        return categoryRecebimentEnum;
    }

    public void setCategoryRecebimentEnum(CategoryRecebimentEnum categoryRecebimentEnum) {
        this.categoryRecebimentEnum = categoryRecebimentEnum;
    }

    public HealthInsurance getHealthInsurance() {
        return healthInsurance;
    }

    public void setHealthInsurance(HealthInsurance healthInsurance) {
        this.healthInsurance = healthInsurance;
    }

}
