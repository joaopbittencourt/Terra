package com.house58.terra.finance.service;

import com.house58.terra.finance.dao.BankAccountRepository;
import com.house58.terra.finance.entity.BankAccount;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;

import java.util.List;
import java.util.UUID;

@Service
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;

    public BankAccountService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    /**
     * Cria ou atualiza os dados cadastrais da conta. O saldo de uma conta existente não é
     * alterado por aqui: ele só deve mudar pelas movimentações (entradas/saídas).
     */
    public BankAccount save(BankAccount bankAccount){
        Timestamp now = Timestamp.from(Instant.now());
        if (bankAccount.getId() != null) {
            BankAccount existing = this.bankAccountRepository.findById(bankAccount.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conta não encontrada"));
            existing.setAccountNumber(bankAccount.getAccountNumber());
            existing.setAccountHolder(bankAccount.getAccountHolder());
            existing.setBank(bankAccount.getBank());
            existing.setCode(bankAccount.getCode());
            existing.setLimitValue(bankAccount.getLimitValue());
            existing.setUpdateAt(now);
            return this.bankAccountRepository.save(existing);
        }
        bankAccount.setCreateAt(now);
        bankAccount.setUpdateAt(now);
        return this.bankAccountRepository.save(bankAccount);
    }

    public List<BankAccount> getAll(){
        return this.bankAccountRepository.findAll();
    }

    public BankAccount getById(UUID bankId){
        return this.bankAccountRepository.getById(bankId);
    }
}
