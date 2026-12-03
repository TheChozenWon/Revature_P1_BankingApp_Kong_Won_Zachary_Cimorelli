package com.team.database;

import java.sql.Connection;
import java.sql.SQLException;

public class PostgresConnectionProvider implements ConnectionProvider {
    @Override 
    public Connection getConnection() throws SQLException{
        return PostgreSQLConnection.getConnection();
    }
}
