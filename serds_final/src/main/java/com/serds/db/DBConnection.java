package com.serds.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL  =
        "jdbc:mysql://localhost:3306/SERDS" +
        "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "serds";
    private static final String PASS = "serds123";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            System.err.println("DB Connection failed: " + e.getMessage());
            return null;
        }
    }
}
