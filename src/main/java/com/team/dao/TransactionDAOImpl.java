package com.team.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.team.applicationModels.Transactions;
import com.team.applicationModels.Transactions.TransactionType;
import com.team.database.PostgreSQLConnection;

public class TransactionDAOImpl implements TransactionDAO{

    @Override
    public Boolean insertIntoTransactions(Transactions t) {
       PreparedStatement ps = null;
        try(Connection conn = PostgreSQLConnection.getConnection()){
            LocalDateTime now = LocalDateTime.now();
            String query = "INSERT INTO bank.transactions VALUES (DEFAULT, ?, ?, ?, ?, ?, ?, ?)";

            ps = conn.prepareStatement(query);

            if(t.getFromAccountId() != 0){
                ps.setInt(1, t.getFromAccountId());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            
            if(t.getToAccountId() != 0){
                ps.setInt(2, t.getToAccountId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            
            //checks if initiated by an employee
            if(t.getInitiatedByEmployeeId() != 0){
                ps.setInt(3, t.getInitiatedByEmployeeId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }

            ps.setObject(4, t.getTransactionType().name(), java.sql.Types.OTHER);
            ps.setBigDecimal(5,t.getAmount());
            ps.setString(6, t.getDescription());
            ps.setObject(7,now);

            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public Boolean insertIntoTransactions(Connection conn, Transactions t) {
        String query = "INSERT INTO bank.transactions VALUES (DEFAULT, ?, ?, ?, ?, ?, ?, ?)";
        try(PreparedStatement ps = conn.prepareStatement(query)){
            LocalDateTime now = LocalDateTime.now();

            if(t.getFromAccountId() != 0){
                ps.setInt(1, t.getFromAccountId());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            
            if(t.getToAccountId() != 0){
                ps.setInt(2, t.getToAccountId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            
            
            //checks if initiated by an employee
            if(t.getInitiatedByEmployeeId() != 0){
                ps.setInt(3, t.getInitiatedByEmployeeId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }

            ps.setObject(4, t.getTransactionType().name(), java.sql.Types.OTHER);
            ps.setBigDecimal(5,t.getAmount());
            ps.setString(6, t.getDescription());
            ps.setObject(7,now);

            ps.executeUpdate();

        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    @Override
    public List<Transactions> findByCustomerId(int id) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Transactions> tList = new ArrayList<>();
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT DISTINCT t.* FROM bank.transactions t "
                +"JOIN bank.accounts a "
                +"ON a.account_id=t.from_account_id OR a.account_id=t.to_account_id "
                +"WHERE customer_id=?";

            ps = conn.prepareStatement(query);

            ps.setInt(1, id);
        
            rs = ps.executeQuery();

            while(rs.next()){
                TransactionType type = TransactionType.valueOf(rs.getString(5));
                Transactions transaction = new Transactions();
                transaction.setTransactionId(rs.getInt(1));
                transaction.setFromAccountId(rs.getInt(2));
                transaction.setToAccountId(rs.getInt(3));
                transaction.setInitiatedByEmployeeId(rs.getInt(4));
                transaction.setTransactionType(type);
                transaction.setAmount(rs.getBigDecimal(6));
                transaction.setDescription(rs.getString(7));
                transaction.setCreatedAt(rs.getObject(8, LocalDateTime.class));

                tList.add(transaction);
            }

        } catch(SQLException e){
            e.printStackTrace();
        }

        return tList;
    }

    @Override
    public List<Transactions> findByDate(LocalDateTime date) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Transactions> tList = new ArrayList<>();
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.transactions WHERE created_at>=? AND created_at<?";

            ps = conn.prepareStatement(query);

            LocalDateTime dayStart = date.toLocalDate().atStartOfDay();

            ps.setObject(1, dayStart);
            ps.setObject(2, dayStart.plusDays(1));
            rs = ps.executeQuery();

            while(rs.next()){
                TransactionType type = TransactionType.valueOf(rs.getString(5));
                Transactions transaction = new Transactions();
                transaction.setTransactionId(rs.getInt(1));
                transaction.setFromAccountId(rs.getInt(2));
                transaction.setToAccountId(rs.getInt(3));
                transaction.setInitiatedByEmployeeId(rs.getInt(4));
                transaction.setTransactionType(type);
                transaction.setAmount(rs.getBigDecimal(6));
                transaction.setDescription(rs.getString(7));
                transaction.setCreatedAt(rs.getObject(8, LocalDateTime.class));

                tList.add(transaction);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }

        return tList;
    }

    @Override
    public List<Transactions> findByDateRange(LocalDateTime start, LocalDateTime end) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Transactions> tList = new ArrayList<>();
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.transactions WHERE created_at BETWEEN ? AND ?";

            ps = conn.prepareStatement(query);

            ps.setObject(1, start);
            ps.setObject(2, end);
            rs = ps.executeQuery();

            while(rs.next()){
                TransactionType type = TransactionType.valueOf(rs.getString(5));
                Transactions transaction = new Transactions();
                transaction.setTransactionId(rs.getInt(1));
                transaction.setFromAccountId(rs.getInt(2));
                transaction.setToAccountId(rs.getInt(3));
                transaction.setInitiatedByEmployeeId(rs.getInt(4));
                transaction.setTransactionType(type);
                transaction.setAmount(rs.getBigDecimal(6));
                transaction.setDescription(rs.getString(7));
                transaction.setCreatedAt(rs.getObject(8, LocalDateTime.class));

                tList.add(transaction);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }

        return tList;
    }

    @Override
    public List<Transactions> findByType(TransactionType type) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Transactions> tList = new ArrayList<>();
        try(Connection conn = PostgreSQLConnection.getConnection()){
            String query = "SELECT * FROM bank.transactions WHERE transaction_type=?";

            ps = conn.prepareStatement(query);

            ps.setObject(1, type, java.sql.Types.OTHER);
            rs = ps.executeQuery();

            while(rs.next()){
                TransactionType tType = TransactionType.valueOf(rs.getString(5));
                Transactions transaction = new Transactions();
                transaction.setTransactionId(rs.getInt(1));
                transaction.setFromAccountId(rs.getInt(2));
                transaction.setToAccountId(rs.getInt(3));
                transaction.setInitiatedByEmployeeId(rs.getInt(4));
                transaction.setTransactionType(tType);
                transaction.setAmount(rs.getBigDecimal(6));
                transaction.setDescription(rs.getString(7));
                transaction.setCreatedAt(rs.getObject(8, LocalDateTime.class));

                tList.add(transaction);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }

        return tList;
    }
    
}
