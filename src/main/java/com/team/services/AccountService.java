package com.team.services;

import com.team.applicationModels.BankAccounts;
import com.team.dao.BankAccountDAO;

public class AccountService {
    private final BankAccountDAO accountDAO;

    public AccountService(BankAccountDAO accountDAO){
        this.accountDAO = accountDAO;
    }

    public void createAccount(BankAccounts account){

    }
}
