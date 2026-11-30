package com.team.database;

import java.sql.Connection;
import java.sql.SQLException;

public class PostgreSQLConnectionTest {
    public static void main(String[] args){
        try(Connection conn = PostgreSQLConnection.getConnection()){
            if(conn.isValid(5)){
                System.out.println("Connection successful!");
            }
        } catch (SQLException e){
            System.out.println("Connection failed");
            System.out.println("SQL State: "+e.getSQLState());
            System.out.println("Message: "+e.getMessage());

        }
    }
}
