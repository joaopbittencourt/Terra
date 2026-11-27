package com.house58.terra.finance.service;

import com.house58.terra.finance.dao.BankAccountRepository;
import com.house58.terra.finance.entity.BankAccount;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;

    public BankAccountService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    public BankAccount save(BankAccount bankAccount){
        return this.bankAccountRepository.save(bankAccount);
    }

    public List<BankAccount> getAll(){
        return this.bankAccountRepository.findAll();
    }

    public BankAccount getById(UUID bankId){
        return this.bankAccountRepository.getById(bankId);
    }
}
