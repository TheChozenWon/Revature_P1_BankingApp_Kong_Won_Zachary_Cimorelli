package com.team.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.team.config.AppConfig;

public class PostgreSQLConnection {
    public static Connection getConnection() throws SQLException {
        String url = AppConfig.getProperty("postgres.url");
        String user = AppConfig.getProperty("postgres.username");
        String pass =  AppConfig.getProperty("postgres.password");
        return DriverManager.getConnection(url,user,pass);
    }
}
