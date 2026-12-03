package com.team.services;

import com.team.applicationModels.Customers;
import com.team.dao.CustomerDAO;
import com.team.exceptions.ValidationException;
import com.team.services.Session.Role;

public class CustomerService {
    private final CustomerDAO customerDAO;
    private final PasswordHasher pwHasher;

    public CustomerService(CustomerDAO customerDAO, PasswordHasher passwordHasher){
        this.customerDAO = customerDAO;
        this.pwHasher = passwordHasher;
    }

    public void register(String firstName, String lastName, String email, String password, String phone, String address) throws ValidationException{
        if(firstName == null || lastName == null || email == null || password == null){
            throw new ValidationException("Some required fields are empty");
        }
        if(firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank()){
            throw new ValidationException("Some required fields are empty");
        }
        
        String cleanFirst = firstName.trim();
        String cleanLast = lastName.trim();
        String cleanEmail = email.trim().toLowerCase();
        String cleanPhone = phone.trim();
        String cleanAddress = address.trim();

        if(cleanFirst.length() > 100 || cleanLast.length() > 100){
            throw new ValidationException("Name exceeds character limit.");
        }
        if(cleanEmail.length() > 200){
            throw new ValidationException("Email exceeds character limit.");
        }
        if(cleanPhone.length() > 20){
            throw new ValidationException("Phone number exceeds character limit.");
        }
        if(cleanAddress.length() > 200){
            throw new ValidationException("Address exceeds character limit.");
        }
        if(password.length() > 60 || password.length() < 8){
            throw new ValidationException("Password must be between 8 and 60 characters.");
        }
        if(customerDAO.findCustomerByEmail(cleanEmail)!=null){
            throw new ValidationException("Email address already exists.");
        }

        Customers newCust = new Customers();

        newCust.setFirstName(cleanFirst);
        newCust.setLastName(cleanLast);
        newCust.setEmail(cleanEmail);
        newCust.setPasswordHash(pwHasher.hash(password));
        newCust.setPhoneNumber(cleanPhone);
        newCust.setAddress(cleanAddress);

        if(!customerDAO.insertIntoCustomers(newCust)){
            throw new IllegalStateException("Could not create account.");
        }
        
    }

    public Session login(String email, String password) throws ValidationException{
        if(email == null || email.isEmpty()){
            throw new ValidationException("Invalid email address or password.");
        }
        String cleanEmail=email.trim().toLowerCase();

        if(password == null || password.isEmpty()){
            throw new ValidationException("Invalid email address or password.");
        }

        Customers customer = customerDAO.findCustomerByEmail(cleanEmail);

        if(customer == null){
            throw new ValidationException("Invalid email address or password.");
        }

        if(!pwHasher.matches(password, customer.getPasswordHash())){
            throw new ValidationException("Invalid email address or password.");
        }

        return new Session(Role.CUSTOMER, customer.getCustomerId());
    }
}
