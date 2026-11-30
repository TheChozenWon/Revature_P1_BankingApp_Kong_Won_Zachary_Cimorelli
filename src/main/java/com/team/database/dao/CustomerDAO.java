package com.team.database.dao;

import java.util.List;

import com.team.applicationModels.Customers;

public interface CustomerDAO {
    public Boolean insertIntoCustomers(Customers c);
    public List<Customers> findAllCustomers();
    public Customers findCustomerById(int id);
    public Customers findCustomerByEmail(String email);
    public Boolean updateCustomer(Customers c);
    public Boolean deleteCustomerById(int id);
}
