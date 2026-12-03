package com.team.services;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {
    private static final int LOG_ROUNDS = 12;

    public String hash(String password){
        if(password == null){
            throw new IllegalArgumentException("Password is required");
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(LOG_ROUNDS));
    }

    public boolean matches(String password, String stored){
        if(password == null || stored == null){
            return false;
        }
        try{
            return BCrypt.checkpw(password, stored);
        } catch(IllegalArgumentException e){
            return false;
        }
    }
}
