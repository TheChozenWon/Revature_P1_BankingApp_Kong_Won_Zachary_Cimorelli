package com.team.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.team.applicationModels.Employees;
import com.team.database.PostgreSQLConnection;

public class EmployeeDAOImpl implements EmployeeDAO{

    @Override
    public Boolean insertIntoEmployees(Employees e) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            LocalDateTime now = LocalDateTime.now();
            String query = "INSERT INTO bank.employees VALUES (DEFAULT, ?, ?, ?, ?, ?, ?)";

            ps = conn.prepareStatement(query);
            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setString(3, e.getEmail());
            ps.setString(4, e.getPasswordHash());
            ps.setString(5, e.getJobTitle());
            ps.setObject(6, now);
            
            ps.executeUpdate();

        } catch(SQLException err){
            err.printStackTrace();
            return false;
        }

        return true;
    }
    

    @Override
    public List<Employees> findAllEmployees() {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Employees> eList = null;

        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.employees";
            ps = conn.prepareStatement(query);

            rs = ps.executeQuery();
            eList = new ArrayList<Employees>();

            while(rs.next()){
                Employees employee = new Employees();
                employee.setEmployeeId(rs.getInt(1));
                employee.setFirstName(rs.getString(2));
                employee.setLastName(rs.getString(3));
                employee.setEmail(rs.getString(4));
                employee.setPasswordHash(rs.getString(5));
                employee.setJobTitle(rs.getString(6));
                employee.setCreatedAt(rs.getObject(7, LocalDateTime.class));

                eList.add(employee);
            }

        } catch(SQLException e){
            e.printStackTrace();
        }

        return eList;
    }

    @Override
    public Employees findEmployeeById(int id) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        Employees employee = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.employees WHERE employee_id=?";
            ps = conn.prepareStatement(query);

            ps.setInt(1, id);
            
            rs=ps.executeQuery();

            while(rs.next()){
                employee = new Employees(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6),
                    rs.getObject(7, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return employee;

    }

    @Override
    public Employees findEmployeeByEmail(String email) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        Employees employee = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.employees WHERE email=?";
            ps = conn.prepareStatement(query);

            ps.setString(1, email);
            
            rs=ps.executeQuery();

            while(rs.next()){
                employee = new Employees(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6),
                    rs.getObject(7, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return employee;
    }

    @Override
    public List<Employees> findEmployeeByJobTitle(String jobTitle) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Employees> eList = null;

        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.employees WHERE job_title=?";
            ps = conn.prepareStatement(query);

            ps.setString(1, jobTitle);

            rs = ps.executeQuery();
            eList = new ArrayList<Employees>();

            while(rs.next()){
                Employees employee = new Employees();
                employee.setEmployeeId(rs.getInt(1));
                employee.setFirstName(rs.getString(2));
                employee.setLastName(rs.getString(3));
                employee.setEmail(rs.getString(4));
                employee.setPasswordHash(rs.getString(5));
                employee.setJobTitle(rs.getString(6));
                employee.setCreatedAt(rs.getObject(7, LocalDateTime.class));

                eList.add(employee);
            }

        } catch(SQLException e){
            e.printStackTrace();
        }

        return eList;
    }

    @Override
    public Boolean updateEmployee(Employees e) {
         PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "UPDATE bank.employees SET "
                +"first_name=?, "
                +"last_name=?, "
                +"email=?, "
                +"password=?, "
                +"job_title=? "
                +"WHERE employee_id=?";
            
            ps = conn.prepareStatement(query);

            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setString(3, e.getEmail());
            ps.setString(4, e.getPasswordHash());
            ps.setString(5, e.getJobTitle());
            ps.setInt(6, e.getEmployeeId());

            ps.executeUpdate();

        } catch(SQLException err){
            err.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public Boolean deleteEmployeeById(int id) {
         PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "DELETE FROM bank.employees WHERE employee_id=?";
            ps=conn.prepareStatement(query);

            ps.setInt(1,id);

            ps.executeUpdate();
        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }
    
}
