package com.house58.terra.finance.controller;

import com.house58.terra.finance.dto.PaymentDTO;
import com.house58.terra.finance.entity.MovementOutput;
import com.house58.terra.finance.service.MakePayment;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/payment")
public class PaymentController {
    private final MakePayment makePayment;

    public PaymentController(MakePayment makePayment) {
        this.makePayment = makePayment;
    }


    @PostMapping("/team")
    public MovementOutput makePaymentOfTeam(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentTeam(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getTherapistMonthlyClosing(),
                paymentDTO.getDescription(),
                paymentDTO.getUser());
    }

    @PostMapping("/businesspartner")
    public MovementOutput makePaymentOfBusinesspartner(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentBusinessPartment(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription(),
                paymentDTO.getUser());
    }

    @PostMapping("/loan")
    public MovementOutput makePaymentOfLoan(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentLoan(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/credit")
    public MovementOutput makePaymentOfCredit(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentCredit(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/legaldepartment")
    public MovementOutput makePaymentOfLegalDepartment(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentLegalDepartment(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/education")
    public MovementOutput makePaymentOfEducation(@RequestBody PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentEducation(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/wather")
    public MovementOutput makePaymentOfWather(PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentWather(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/energy")
    public MovementOutput makePaymentOfEnergy(PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentEnergy(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription());
    }

    @PostMapping("/contability")
    public MovementOutput makePaymentOfContability(PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentBusinessPartment(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription(),
                paymentDTO.getUser());
    }

    @PostMapping("/Withdrawal")
    public MovementOutput makePaymentOfWithdrawal(PaymentDTO paymentDTO){
        return this.makePayment.registerPaymentBusinessPartment(
                paymentDTO.getValue(),
                paymentDTO.getPaymentMethodEnum(),
                paymentDTO.getCategoryPaymentEnum(),
                paymentDTO.getBankAccount(),
                paymentDTO.getDescription(),
                paymentDTO.getUser());
    }
}
