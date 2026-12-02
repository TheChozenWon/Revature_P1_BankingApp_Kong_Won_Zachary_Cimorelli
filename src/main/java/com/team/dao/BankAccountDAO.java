package com.team.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountStatus;

public interface BankAccountDAO {
    public Boolean insertIntoBankAccounts(BankAccounts account);
    public BankAccounts findByBankAccountId(int id);
    public BankAccounts findByBankAccountNumber(String accountNumber);
    public List<BankAccounts> findByCustomerId(int id);
    public Boolean updateBankAccount(BankAccounts account);
    public Boolean updateBalance(int id, BigDecimal newBalance);
    public Boolean updateBalance(Connection conn, int id, BigDecimal newBalance);
    public Boolean updateStatus(int id, AccountStatus status);
}
