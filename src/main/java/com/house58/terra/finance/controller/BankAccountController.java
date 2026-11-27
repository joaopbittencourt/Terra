package com.house58.terra.finance.controller;

import com.house58.terra.finance.dao.BalanceRepository;
import com.house58.terra.finance.dao.CostRepository;
import com.house58.terra.finance.dao.InvoiceRepository;
import com.house58.terra.finance.dao.MovementInputRepository;
import com.house58.terra.finance.dto.DepositDTO;
import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.MovementInput;
import com.house58.terra.finance.service.BankAccountService;
import com.house58.terra.finance.service.ReceiveDeposit;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController 
@RequestMapping("/bankaccount")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    private BankAccount registerBankAccount(@RequestBody BankAccount bankAccount){
        return this.bankAccountService.save(bankAccount);
    }

    @GetMapping
    private List<BankAccount> getAll(){
        return  this.bankAccountService.getAll();
    }
}
