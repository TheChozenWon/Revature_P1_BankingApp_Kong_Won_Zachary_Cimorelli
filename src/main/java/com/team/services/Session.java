package com.team.services;

public class Session {
    public enum Role {
        CUSTOMER,
        EMPLOYEE
    }

    private final Role role;
    private final int userId;

    public Session(Role role, int userId){
        this.role = role;
        this.userId = userId;
    }

    public Role getRole(){
        return role;
    }

    public int getUserId(){
        return userId;
    }

    public boolean isCustomer(){
        return role == Role.CUSTOMER;
    }

    public boolean isEmployee(){
        return role == Role.EMPLOYEE;
    }

}
