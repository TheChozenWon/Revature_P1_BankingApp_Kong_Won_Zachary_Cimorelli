package com.team.services;

import java.security.SecureRandom;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountType;
import com.team.dao.BankAccountDAO;

public class AccountService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final BankAccountDAO accountDAO;

    public AccountService(BankAccountDAO accountDAO){
        this.accountDAO = accountDAO;
    }

    public void createAccount(Session session, AccountType type){
        if(session == null){
            
        }
    }



    //Helper method to generate account #'s
    private String generateAccountNumber(){
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 10; i++){
            sb.append(RANDOM.nextInt(10));
        }

        return sb.toString();
    }

    //Generates unique account numbers, calls db to ensure uniqueness.
    private String generateUniqueAccountNumber(){
        for(int attempt = 0; attempt < 10; attempt++){
            String candidate = generateAccountNumber();
            if(accountDAO.findByBankAccountNumber(candidate)==null){
                return candidate;
            }
        }
        throw new IllegalStateException("Couldn't generate account number");
    }

}
