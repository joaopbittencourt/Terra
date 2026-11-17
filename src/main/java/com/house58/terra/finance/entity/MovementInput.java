package com.house58.terra.finance.entity;

import com.house58.terra.contract.entity.Contract;
import com.house58.terra.finance.enumm.CategoryRecebimentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;


@Entity(name = "movement-input")
public class MovementInput {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private BigDecimal value;
    private String description;
    private BankAccount bankAccount;
    @ManyToOne
    private Contract contract;
    private CategoryRecebimentEnum categoryRecebimentEnum;
    private PaymentMethodEnum paymentMethodEnum;
    private HealthInsurance healthInsurance;
    @Column(name="user_str")
    private String user;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    public MovementInput() {

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
    }

    public PaymentMethodEnum getPaymentMethodEnum() {
        return paymentMethodEnum;
    }

    public void setPaymentMethodEnum(PaymentMethodEnum paymentMethodEnum) {
        this.paymentMethodEnum = paymentMethodEnum;
    }
}
