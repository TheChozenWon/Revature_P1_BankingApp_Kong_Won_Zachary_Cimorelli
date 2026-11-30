package com.team.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgreSQLConnection {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("CONN_URL");
        String user = System.getenv("CONN_USER");
        String pass = System.getenv("CONN_PASS"); 
        return DriverManager.getConnection(url,user,pass);
    }
}
