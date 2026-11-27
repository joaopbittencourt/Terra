package com.house58.terra.finance.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;


@MappedSuperclass
public abstract class FinancialFlow implements Serializable {
    private BigDecimal value;
    private String description;
    private PaymentMethodEnum paymentMethodEnum;
    @ManyToOne(fetch = FetchType.EAGER)
    private BankAccount bankAccount;
    @Column(name = "user-str")
    private String user;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PaymentMethodEnum getPaymentMethodEnum() {
        return paymentMethodEnum;
    }

    public void setPaymentMethodEnum(PaymentMethodEnum paymentMethodEnum) {
        this.paymentMethodEnum = paymentMethodEnum;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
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
}
