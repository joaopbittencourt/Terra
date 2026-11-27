package com.house58.terra.finance.entity;

import com.house58.terra.finance.enumm.CategoryPaymentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;


@Entity
public class MovementOutput extends FinancialFlow implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private TherapistMonthlyClosing therapistMonthlyClosing;
    private CategoryPaymentEnum categoryPaymentEnum;

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public TherapistMonthlyClosing getTherapistMonthlyClosing() {
        return therapistMonthlyClosing;
    }

    public void setTherapistMonthlyClosing(TherapistMonthlyClosing therapistMonthlyClosing) {
        this.therapistMonthlyClosing = therapistMonthlyClosing;
    }

    public CategoryPaymentEnum getCategoryPaymentEnum() {
        return categoryPaymentEnum;
    }

    public void setCategoryPaymentEnum(CategoryPaymentEnum categoryPaymentEnum) {
        this.categoryPaymentEnum = categoryPaymentEnum;
    }
}
