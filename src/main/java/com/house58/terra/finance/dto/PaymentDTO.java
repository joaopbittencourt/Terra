package com.house58.terra.finance.dto;

import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.finance.enumm.CategoryPaymentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.user.entity.User;

import java.math.BigDecimal;

public class PaymentDTO {
    private BigDecimal value;
    private PaymentMethodEnum paymentMethodEnum;
    private CategoryPaymentEnum categoryPaymentEnum;
    private TherapistMonthlyClosing therapistMonthlyClosing;
    private BankAccount bankAccount;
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

    public CategoryPaymentEnum getCategoryPaymentEnum() {
        return categoryPaymentEnum;
    }

    public void setCategoryPaymentEnum(CategoryPaymentEnum categoryPaymentEnum) {
        this.categoryPaymentEnum = categoryPaymentEnum;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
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

    public TherapistMonthlyClosing getTherapistMonthlyClosing() {
        return therapistMonthlyClosing;
    }

    public void setTherapistMonthlyClosing(TherapistMonthlyClosing therapistMonthlyClosing) {
        this.therapistMonthlyClosing = therapistMonthlyClosing;
    }
}
