package com.house58.terra.finance.dto;

import com.house58.terra.contract.entity.Contract;
import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.finance.enumm.CategoryPaymentEnum;
import com.house58.terra.finance.enumm.CategoryRecebimentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import com.house58.terra.user.entity.User;

import java.math.BigDecimal;

public class DepositDTO {
    private BigDecimal value;
    private PaymentMethodEnum paymentMethodEnum;
    private CategoryRecebimentEnum categoryRecebimentEnum;
    private BankAccount bankAccount;
    private HealthInsurance healthInsurance;
    private Contract contract;
    private String description;
    private User user;

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public PaymentMethodEnum getPaymentMethodEnum() {
        return paymentMethodEnum;
    }

    public void setPaymentMethodEnum(PaymentMethodEnum paymentMethodEnum) {
        this.paymentMethodEnum = paymentMethodEnum;
    }

    public CategoryRecebimentEnum getCategoryRecebimentEnum() {
        return categoryRecebimentEnum;
    }

    public void setCategoryRecebimentEnum(CategoryRecebimentEnum categoryRecebimentEnum) {
        this.categoryRecebimentEnum = categoryRecebimentEnum;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
    }

    public HealthInsurance getHealthInsurance() {
        return healthInsurance;
    }

    public void setHealthInsurance(HealthInsurance healthInsurance) {
        this.healthInsurance = healthInsurance;
    }

    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
