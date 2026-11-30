package com.team.database.dao;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;

import com.team.applicationModels.Transactions;
import com.team.applicationModels.Transactions.TransactionType;

public interface TransactionDAO {
    public Boolean insertIntoTransactions(Transactions t);
    public Boolean insertIntoTransactions(Connection conn, Transactions t);
    public List<Transactions> findByCustomerId(int id);
    public List<Transactions> findByDate(LocalDateTime date);
    public List<Transactions> findByDateRange(LocalDateTime start, LocalDateTime end);
    public List<Transactions> findByType(TransactionType type);
}
