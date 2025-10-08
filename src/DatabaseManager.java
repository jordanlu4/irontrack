// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: singleton that provides DB connection
// Last Modified: 7/22/2025

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    /*
    ======= Singleton =======
    There’s exactly one shared JDBC connection across the whole app, avoiding multiple opens/closes or mismatched configs.
    */
    private static final DatabaseManager instance = new DatabaseManager();
    // the shared database connection
    private Connection conn;

    // private constructor so no one else can create an instance
    private DatabaseManager() {
        try {
            // make sure the sqlite driver is loaded
            Class.forName("org.sqlite.JDBC");
            // open (or create) the database file in src/
            conn = DriverManager.getConnection("jdbc:sqlite:src/irontrack.db");
        } catch (ClassNotFoundException e) {
            // if the driver isn't on the classpath, error
            throw new RuntimeException("sqlite driver not found on classpath", e);
        } catch (SQLException e) {
            // something went wrong opening the file or talking to sqlite
            throw new RuntimeException("failed to connect to database", e);
        }
    }

    // give everyone access to the single instance
    public static DatabaseManager getInstance() {
        return instance;
    }

    // return the shared connection for DAOs to use
    public Connection getConnection() {
        return conn;
    }
}
