package com.house58.terra.finance.dao;

import com.house58.terra.finance.entity.BankAccount;
import com.house58.terra.finance.entity.MovementInput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@EnableJpaRepositories
public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {

}
