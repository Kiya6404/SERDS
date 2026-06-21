package com.serds.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Runs schema.sql then seed.sql on startup.
 * Safe to run every time — all statements use IF NOT EXISTS / INSERT IGNORE.
 */
public class DatabaseInitializer {

   

    public void initialize() {
        System.out.println("Initializing database...");
        runSqlFile("/schema.sql");
        runSqlFile("/seed.sql");
        System.out.println("Database ready.");
    }

    

    private void runSqlFile(String resource) {
        String sql = loadResource(resource);
        if (sql.isEmpty()) {
            System.err.println("Warning: " + resource + " is empty or not found.");
            return;
        }
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            for (String stmt : sql.split(";")) {
    // Remove comment lines before trimming
    String s = stmt.replaceAll("(?m)^\\s*--.*$", "").trim();
    if (s.isEmpty()) continue;
                try {
                    st.execute(s);
                } catch (SQLException e) {
                    // 1061 = duplicate index — safe to ignore on re-run
                    // 1060 = duplicate column — safe to ignore
                    if (e.getErrorCode() != 1061 && e.getErrorCode() != 1060) {
                        System.err.println("SQL warning [" + resource + "]: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to run " + resource + ": " + e.getMessage());
        }
    }

    private String loadResource(String path) {
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) return "";
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return br.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            System.err.println("Could not read " + path + ": " + e.getMessage());
            return "";
        }
    }
}
