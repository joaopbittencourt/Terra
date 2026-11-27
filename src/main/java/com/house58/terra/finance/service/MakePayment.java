package com.house58.terra.finance.service;

import com.house58.terra.finance.dao.BankAccountRepository;
import com.house58.terra.finance.dao.MovementOutputRepository;
import com.house58.terra.finance.dao.TherapistMonthlyClosingRepository;
import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.MovementOutput;
import com.house58.terra.finance.entity.TherapistMonthlyClosing;
import com.house58.terra.finance.enumm.CategoryPaymentEnum;
import com.house58.terra.finance.enumm.PaymentMethodEnum;
import com.house58.terra.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Service
public class MakePayment {

    private final MovementOutputRepository movementOutputRepository;
    private final TherapistMonthlyClosingRepository therapistMonthlyClosingRepository;
    private final BankAccountService bankAccountService;

    public MakePayment(
            MovementOutputRepository movementOutputRepository,
            TherapistMonthlyClosingRepository therapistMonthlyClosingRepository, BankAccountService bankAccountService) {
        this.movementOutputRepository = movementOutputRepository;
        this.therapistMonthlyClosingRepository = therapistMonthlyClosingRepository;
        this.bankAccountService = bankAccountService;
    }

    public MovementOutput registerPaymentTeam(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, TherapistMonthlyClosing therapistMonthlyClosing, String description, User user) {
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        therapistMonthlyClosing.setUpdatedAt(Timestamp.from(Instant.now()));
        movementOutput1.setTherapistMonthlyClosing(therapistMonthlyClosing);
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.THERAPIST);
        
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento de honorarios: "+therapistMonthlyClosing.getTherapist().getName()+" Fechamento: "+therapistMonthlyClosing.getId().toString());
        movementOutput1.setUser(this.getUsuarioAtual());
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.saveAndFlush(movementOutput1);
    }

    public MovementOutput registerPaymentBusinessPartment(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description, User user){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.BUSINESSPARTNER);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pro-labore : "+user.getName()+" - "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentLoan(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.LOAN);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Emprestimos: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentCredit(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
       // String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.CREDTIT);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Cartão: "+description);
       // movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentLegalDepartment(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.LEGALDEPARTMENT);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Juridico: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentEducation(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.EDUCATION);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Cursos: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentWather(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.WATHER);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Conta de agua: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentEnergy(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.ENERGY);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Conta de Luz: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentContability(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum, BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.CONTABLITY);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Contabilidade: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentMobility(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum,  BankAccount  bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.MOBILITY);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Pagamento Juridico: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public MovementOutput registerPaymentWithdrawal(BigDecimal value, PaymentMethodEnum paymentMethodEnum, CategoryPaymentEnum categoryPaymentEnum,  BankAccount bankAccount, String description){
        MovementOutput movementOutput1 = new MovementOutput();
        //PONTO DE ATENÇÃ0, VERIFIQUE PARA GARANTIR QUE SEMPRE ESTAR RETORNANDO O CONTRATO ATIVO
        //movementOutput1.setTherapistMonthlyClosing();
        movementOutput1.setValue(value);
        BankAccount bankAccount1 = this.getBankAccount(bankAccount.getId());
        bankAccount1.setBalance(bankAccount1.getBalance().subtract(value));
        String user1 = this.getUsuarioAtual();
        movementOutput1.setCategoryPaymentEnum(CategoryPaymentEnum.WITHDRAWAL);
        movementOutput1.setPaymentMethodEnum(paymentMethodEnum);
        movementOutput1.setBankAccount(bankAccount1);
        movementOutput1.setDescription("Saque do Caixa: "+description);
        movementOutput1.setUser(user1);
        movementOutput1.setCreatedAt(Timestamp.from(Instant.now()));

        return this.movementOutputRepository.save(movementOutput1);
    }

    public String getUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario não autenticado");
        }
        return authentication.getPrincipal().toString();
    }

    private BankAccount getBankAccount(UUID bankId){
        BankAccount bankAccount = this.bankAccountService.getById(bankId);
        if(null == bankAccount)
            throw new RuntimeException("Banco não encontrado");
        return bankAccount;
    }

}
