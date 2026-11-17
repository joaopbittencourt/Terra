package com.house58.terra.finance.entity;

import com.house58.terra.finance.enumm.CategoryPaymentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;


@Entity(name = "movement-output")
public class MovementOutput implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private BigDecimal value;
    private String description;
    private TherapistMonthlyClosing therapistMonthlyClosing;
    private CategoryPaymentEnum categoryPaymentEnum;
    private PaymentMethodEnum paymentMethodEnum;
    private BankAccount bankAccount;
    @Column(name="user_str")
    private String user;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public MovementOutput() {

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

    public TherapistMonthlyClosing getTherapistMonthlyClosing() {
        return therapistMonthlyClosing;
    }

    public void setTherapistMonthlyClosing(TherapistMonthlyClosing therapistMonthlyClosing) {
        this.therapistMonthlyClosing = therapistMonthlyClosing;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public PaymentMethodEnum getPaymentMethodEnum() {
        return paymentMethodEnum;
    }

    public void setPaymentMethodEnum(PaymentMethodEnum paymentMethodEnum) {
        this.paymentMethodEnum = paymentMethodEnum;
    }
}
