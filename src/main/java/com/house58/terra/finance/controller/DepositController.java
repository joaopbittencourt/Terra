package com.house58.terra.finance.controller;

import com.house58.terra.finance.dao.BalanceRepository;
import com.house58.terra.finance.dao.CostRepository;
import com.house58.terra.finance.dao.InvoiceRepository;
import com.house58.terra.finance.dao.MovementInputRepository;
import com.house58.terra.finance.dto.DepositDTO;
import com.house58.terra.finance.entity.MovementInput;
import com.house58.terra.finance.service.ReceiveDeposit;
import com.house58.terra.finance.service.ReceivePayment;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/inflow")
public class DepositController {

    private final BalanceRepository balanceRepository;
    private final CostRepository costRepository;
    private final InvoiceRepository invoiceRepository;
    private final MovementInputRepository movementRepository;
    private final ReceiveDeposit receiveDeposit;

    public DepositController(BalanceRepository balanceRepository, CostRepository costRepository, InvoiceRepository invoiceRepository, MovementInputRepository movementRepository, ReceiveDeposit receiveDeposit){
        this.balanceRepository = balanceRepository;
        this.costRepository = costRepository;
        this.invoiceRepository = invoiceRepository;
        this.movementRepository = movementRepository;
        this.receiveDeposit = receiveDeposit;
    }

    @PostMapping("/healthinsurance")
    private MovementInput registerMovimentInputOfHealthinsurance(@RequestBody DepositDTO depositDTO){

        return this.receiveDeposit.registerMovemenmtHealthinsurance(
                depositDTO.getDescription(),
                depositDTO.getValue(),
                depositDTO.getPaymentMethodEnum(),
                depositDTO.getHealthInsurance(),
                depositDTO.getBankAccount()
        );
    }

    @PostMapping("/aport")
    private MovementInput registerMovimentInputOfAport(@RequestBody DepositDTO depositDTO){

        return this.receiveDeposit.registerMovemenmtAport(
                depositDTO.getDescription(),
                depositDTO.getValue(),
                depositDTO.getPaymentMethodEnum(),
                depositDTO.getBankAccount()
        );
    }

    @PostMapping("/particular")
    private MovementInput registerMovimentInputOfParticular(@RequestBody DepositDTO depositDTO){

        return this.receiveDeposit.registerMovemenmtParticular(
                depositDTO.getDescription(),
                depositDTO.getValue(),
                depositDTO.getPaymentMethodEnum(),
                depositDTO.getContract(),
                depositDTO.getBankAccount()
        );
    }

    @PostMapping("/loan")
    private MovementInput registerMovimentInputOfLoan(@RequestBody DepositDTO depositDTO){

        return this.receiveDeposit.registerMovemenmtLoan(
                depositDTO.getDescription(),
                depositDTO.getValue(),
                depositDTO.getPaymentMethodEnum(),
                depositDTO.getBankAccount()
        );
    }

}
