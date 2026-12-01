package com.databaseproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * the single place where the program connects to the Access database
 * DatabaseConnection
 */
public class DatabaseConnection {
    private static final String DATABASE_FILE = "Hotel_Management_DB.accdb";
    
    /**
     * method that creates a connection to the MS Access Database
     * @return Connection object used for querying data
     * @throws SQLException if the database file cannot be found or opened
     */
    public Connection getConnection() throws SQLException {
        Path workingDirectory = Paths.get(System.getProperty("user.dir"));
        Path databasePath = workingDirectory.resolve(DATABASE_FILE);
        if (!Files.isRegularFile(databasePath)) {
            databasePath = workingDirectory.resolve("database_project_maven_folder")
                    .resolve(DATABASE_FILE);
        }
        if (!Files.isRegularFile(databasePath)) {
            throw new SQLException("Database file not found. Expected "
                    + workingDirectory.resolve(DATABASE_FILE) + " or "
                    + workingDirectory.resolve("database_project_maven_folder")
                            .resolve(DATABASE_FILE));
        }

        String databaseUrl = "jdbc:ucanaccess://" + databasePath.toAbsolutePath()
                .toString().replace('\\', '/');
        return DriverManager.getConnection(databaseUrl);
    }
}