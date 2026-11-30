package com.team.database.dao;

import java.util.List;

import com.team.applicationModels.Employees;

public interface EmployeeDAO {
    public Boolean insertIntoEmployees(Employees e);
    public List<Employees> findAllEmployees();
    public Employees findEmployeeById(int id);
    public Employees findEmployeeByEmail(String email);
    public List<Employees> findEmployeeByJobTitle(String jobTitle);
    public Boolean updateEmployee(Employees e);
    public Boolean deleteEmployeeById(int id);
}
