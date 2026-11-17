package com.house58.terra.finance.service;

import com.house58.terra.contract.entity.Contract;
import com.house58.terra.finance.dao.MovementInputRepository;
import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.MovementInput;
import com.house58.terra.finance.enumm.CategoryRecebimentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.healthinsurance.entity.HealthInsurance;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@Service
public class ReceiveDeposit {

    private final MovementInputRepository movementInputRepository;

    public ReceiveDeposit(MovementInputRepository movementInputRepository) {
        this.movementInputRepository = movementInputRepository;
    }

    private MovementInput registerMovemenmtHealthinsurance(String description, BigDecimal value, PaymentMethodEnum paymentMethodEnum, HealthInsurance healthInsurance, BankAccount bankAccount){
        MovementInput movementInput1 = new MovementInput();
        movementInput1.setDescription("Pagamento do plano: "+healthInsurance.getName()+". "+description);
        movementInput1.setCategoryRecebimentEnum(CategoryRecebimentEnum.HEALTHINSURANCE);
        movementInput1.setHealthInsurance(healthInsurance);
        movementInput1.setBankAccount(bankAccount);
        movementInput1.setPaymentMethodEnum(paymentMethodEnum);
        movementInput1.setValue(value);
        movementInput1.setUser(this.getUsuarioAtual());
        movementInput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementInputRepository.save(movementInput1);
    }

    private MovementInput registerMovemenmtAport(String description, BigDecimal value, PaymentMethodEnum paymentMethodEnum, BankAccount bankAccount){
        MovementInput movementInput1 = new MovementInput();
        movementInput1.setDescription(description);
        movementInput1.setCategoryRecebimentEnum(CategoryRecebimentEnum.APORT);
        movementInput1.setBankAccount(bankAccount);
        movementInput1.setValue(value);
        movementInput1.setUser(this.getUsuarioAtual());
        movementInput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementInputRepository.save(movementInput1);
    }

    private MovementInput registerMovemenmtParticular(String description, BigDecimal value, PaymentMethodEnum paymentMethodEnum, Contract contract, BankAccount bankAccount){
        MovementInput movementInput1 = new MovementInput();
        movementInput1.setDescription(description);
        movementInput1.setCategoryRecebimentEnum(CategoryRecebimentEnum.PARTICULAR);
        movementInput1.setBankAccount(bankAccount);
        movementInput1.setContract(contract);
        movementInput1.setValue(value);
        movementInput1.setUser(this.getUsuarioAtual());
        movementInput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementInputRepository.save(movementInput1);
    }

    private MovementInput registerMovemenmtLoan(String description, BigDecimal value, PaymentMethodEnum paymentMethodEnum, BankAccount bankAccount){
        MovementInput movementInput1 = new MovementInput();
        movementInput1.setDescription(description);
        movementInput1.setCategoryRecebimentEnum(CategoryRecebimentEnum.LOAN);
        movementInput1.setBankAccount(bankAccount);
        movementInput1.setValue(value);
        movementInput1.setUser(this.getUsuarioAtual());
        movementInput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementInputRepository.save(movementInput1);
    }

    public String getUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario não autenticado");
        }
        return authentication.getPrincipal().toString();
    }
}
