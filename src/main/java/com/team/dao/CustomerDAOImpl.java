package com.team.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
//import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.team.applicationModels.Customers;
import com.team.database.PostgreSQLConnection;

public class CustomerDAOImpl implements CustomerDAO{

    @Override
    public Boolean insertIntoCustomers(Customers c) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            LocalDateTime now = LocalDateTime.now();
            String query = "INSERT INTO bank.customers VALUES (DEFAULT, ?, ?, ?, ?, ?, ?, ?)";

            ps = conn.prepareStatement(query);
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getLastName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPasswordHash());
            ps.setString(5, c.getPhoneNumber());
            ps.setString(6, c.getAddress());
            ps.setObject(7, now);
            
            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public List<Customers> findAllCustomers() {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Customers> cList = null;

        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.customers";
            ps = conn.prepareStatement(query);

            rs = ps.executeQuery();
            cList = new ArrayList<Customers>();

            while(rs.next()){
                Customers customer = new Customers();
                customer.setCustomerId(rs.getInt(1));
                customer.setFirstName(rs.getString(2));
                customer.setLastName(rs.getString(3));
                customer.setEmail(rs.getString(4));
                customer.setPasswordHash(rs.getString(5));
                customer.setPhoneNumber(rs.getString(6));
                customer.setAddress(rs.getString(7));
                customer.setCreatedAt(rs.getObject(8, LocalDateTime.class));

                cList.add(customer);
            }

        } catch(SQLException e){
            e.printStackTrace();
        }

        return cList;

    }

    @Override
    public Customers findCustomerById(int id) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        Customers customer = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.customers WHERE customer_id=?";
            ps = conn.prepareStatement(query);

            ps.setInt(1, id);
            
            rs=ps.executeQuery();

            while(rs.next()){
                customer = new Customers(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6),
                    rs.getString(7),
                    rs.getObject(8, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return customer;

    }

    @Override
    public Customers findCustomerByEmail(String email) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        Customers customer = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.customers WHERE email=?";
            ps = conn.prepareStatement(query);

            ps.setString(1, email);
            
            rs=ps.executeQuery();

            while(rs.next()){
                customer = new Customers(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6),
                    rs.getString(7),
                    rs.getObject(8, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return customer;
    }

    @Override
    public Boolean updateCustomer(Customers c) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "UPDATE bank.customers SET "
                +"first_name=?, "
                +"last_name=?, "
                +"email=?, "
                +"password=?, "
                +"phone_number=?, "
                +"address=? "
                +"WHERE customer_id=?";
            
            ps = conn.prepareStatement(query);

            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getLastName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPasswordHash());
            ps.setString(5, c.getPhoneNumber());
            ps.setString(6, c.getAddress());
            ps.setInt(7, c.getCustomerId());

            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public Boolean deleteCustomerById(int id) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "DELETE FROM bank.customers WHERE customer_id=?";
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
