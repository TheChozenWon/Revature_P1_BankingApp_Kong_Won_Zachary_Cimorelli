package com.team.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountStatus;
import com.team.applicationModels.BankAccounts.AccountType;
import com.team.database.PostgreSQLConnection;

public class BankAccountDAOImpl implements BankAccountDAO{

    @Override
    public Boolean insertIntoBankAccounts(BankAccounts account) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            LocalDateTime now = LocalDateTime.now();
            String query = "INSERT INTO bank.accounts VALUES (DEFAULT, ?, ?, ?, ?, ?, ?)";
            ps=conn.prepareStatement(query);

            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountNumber());
            ps.setBigDecimal(3, account.getBalance());
            ps.setObject(4, account.getAccountType().name(), java.sql.Types.OTHER);
            ps.setObject(5, account.getStatus().name(), java.sql.Types.OTHER);
            ps.setObject(6, now);

            ps.executeUpdate();
        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public BankAccounts findByBankAccountId(int id) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        BankAccounts account = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.accounts WHERE account_id=?";
            ps=conn.prepareStatement(query);

            ps.setInt(1, id);

            rs=ps.executeQuery();

            while(rs.next()){
                AccountType type = AccountType.valueOf(rs.getString(5));
                AccountStatus status = AccountStatus.valueOf(rs.getString(6));

                account = new BankAccounts(
                    rs.getInt(1),
                    rs.getInt(2),
                    rs.getString(3),
                    type,
                    rs.getBigDecimal(4),
                    status,
                    rs.getObject(7, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return account;

    }

    @Override 
    public BankAccounts findByBankAccountNumber(String accountNumber){
        PreparedStatement ps = null;
        ResultSet rs = null;
        BankAccounts account = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.accounts WHERE account_number=?";
            ps=conn.prepareStatement(query);

            ps.setString(1, accountNumber);

            rs=ps.executeQuery();

            while(rs.next()){
                AccountType type = AccountType.valueOf(rs.getString(5));
                AccountStatus status = AccountStatus.valueOf(rs.getString(6));

                account = new BankAccounts(
                    rs.getInt(1),
                    rs.getInt(2),
                    rs.getString(3),
                    type,
                    rs.getBigDecimal(4),
                    status,
                    rs.getObject(7, LocalDateTime.class)
                );
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return account;
    }

    @Override
    public List<BankAccounts> findByCustomerId(int id) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<BankAccounts> aList = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.accounts where customer_id=?";
            ps = conn.prepareStatement(query);

            ps.setInt(1, id);

            rs=ps.executeQuery();
            aList = new ArrayList<BankAccounts>();

            while(rs.next()){
                AccountType type = AccountType.valueOf(rs.getString(5));
                AccountStatus status = AccountStatus.valueOf(rs.getString(6));

                BankAccounts account = new BankAccounts();
                account.setAccountId(rs.getInt(1));
                account.setCustomerId(rs.getInt(2));
                account.setAccountNumber(rs.getString(3));
                account.setBalance(rs.getBigDecimal(4));
                account.setAccountType(type);
                account.setStatus(status);
                account.setCreatedAt(rs.getObject(7, LocalDateTime.class));

                aList.add(account);
            }

        } catch(SQLException e){
            e.printStackTrace();
        }

        return aList;
    }

    @Override
    public Boolean updateBankAccount(BankAccounts account) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "UPDATE bank.accounts SET "
                +"customer_id=?, "
                +"account_number=? "
                +"WHERE account_id=?";
            
                ps=conn.prepareStatement(query);

                ps.setInt(1, account.getCustomerId());
                ps.setString(2, account.getAccountNumber());
                ps.setInt(3, account.getAccountId());

                ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public Boolean updateBalance(int id, BigDecimal newBalance) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "UPDATE bank.accounts SET "
                +"balance=? "
                +"WHERE account_id=?";
            
            ps = conn.prepareStatement(query);

            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, id);

            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public Boolean updateBalance(Connection conn, int id, BigDecimal newBalance) {
       String query = "UPDATE bank.accounts SET "
                +"balance=? "
                +"WHERE account_id=?";
        try(PreparedStatement ps = conn.prepareStatement(query)){
                ps.setBigDecimal(1, newBalance);
                ps.setInt(2, id);

                ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }
        
        return true;
    }

    @Override
    public Boolean updateStatus(int id, AccountStatus status) {
        PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "UPDATE bank.accounts SET "
                +"account_status=? "
                +"WHERE account_id=?";
            
            ps = conn.prepareStatement(query);

            ps.setObject(1, status.name(), java.sql.Types.OTHER);
            ps.setInt(2,id);

            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }
    
}
