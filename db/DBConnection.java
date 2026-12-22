package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DBConnection {
    // Render sets DB_PATH=/var/data/bmsce_oops_lab.db.
    // Locally, the database remains bmsce_oops_lab.db in the project folder.
    private static final String DB_PATH =
        System.getenv().getOrDefault("DB_PATH", "bmsce_oops_lab.db");
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found! Put sqlite-jdbc JAR inside lib/");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initDatabase() throws SQLException {
        try {
            Path dbPath = Paths.get(DB_PATH).toAbsolutePath().getParent();
            if (dbPath != null) {
                Files.createDirectories(dbPath);
            }
        } catch (Exception e) {
            throw new SQLException("Could not create SQLite database directory: " + e.getMessage(), e);
        }

        String[] tables = {
            // Program 1: Student
            "CREATE TABLE IF NOT EXISTS students (" +
                "usn TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL)",

            // Program 2: Book
            "CREATE TABLE IF NOT EXISTS books (" +
                "book_id INTEGER PRIMARY KEY, " +
                "title TEXT NOT NULL, " +
                "author TEXT NOT NULL, " +
                "price REAL NOT NULL)",

            // Program 3a: Energy Source
            "CREATE TABLE IF NOT EXISTS energy_sources (" +
                "source_id TEXT PRIMARY KEY, " +
                "source_name TEXT NOT NULL, " +
                "source_type TEXT NOT NULL, " +
                "energy_kwh REAL NOT NULL, " +
                "efficiency REAL NOT NULL)",

            // Program 3b: Parking Charge
            "CREATE TABLE IF NOT EXISTS parking_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "vehicle_no TEXT NOT NULL, " +
                "vehicle_type TEXT NOT NULL, " +
                "hours INTEGER NOT NULL, " +
                "charge REAL NOT NULL)",

            // Program 4: Banking Packages (transaction & reports)
            "CREATE TABLE IF NOT EXISTS bank_accounts (" +
                "account_no TEXT PRIMARY KEY, " +
                "balance REAL NOT NULL)",

            "CREATE TABLE IF NOT EXISTS bank_transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "account_no TEXT NOT NULL, " +
                "tx_type TEXT NOT NULL, " +
                "amount REAL NOT NULL, " +
                "balance_after REAL NOT NULL, " +
                "tx_time DATETIME DEFAULT CURRENT_TIMESTAMP)",

            // Program 5: Railway Reservation (Exceptions)
            "CREATE TABLE IF NOT EXISTS railway_reservations (" +
                "seat_no INTEGER PRIMARY KEY, " +
                "passenger_name TEXT NOT NULL, " +
                "status TEXT NOT NULL)",

            // Program 6: Email String Operations
            "CREATE TABLE IF NOT EXISTS email_analysis_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "raw_email TEXT NOT NULL, " +
                "username TEXT, " +
                "domain TEXT, " +
                "is_bmsce INTEGER, " +
                "updated_email TEXT)",

            // Program 7: Bus Reservation (Multithreading)
            "CREATE TABLE IF NOT EXISTS bus_bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "seat_no INTEGER NOT NULL, " +
                "customer_name TEXT NOT NULL, " +
                "sync_mode TEXT NOT NULL, " +
                "booking_status TEXT NOT NULL)",

            // Program 8: Online Examination Result (Enum & Autoboxing)
            "CREATE TABLE IF NOT EXISTS exam_results (" +
                "usn TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "marks INTEGER NOT NULL, " +
                "result_status TEXT NOT NULL)",

            // Program 9: Hospital Patient Record (Generics)
            "CREATE TABLE IF NOT EXISTS patient_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "record_type TEXT NOT NULL, " +
                "patient_id TEXT NOT NULL, " +
                "doctor_assigned TEXT NOT NULL)",

            // Program 10a: Bus Route Management (LinkedList)
            "CREATE TABLE IF NOT EXISTS bus_routes (" +
                "stop_order INTEGER PRIMARY KEY, " +
                "stop_name TEXT NOT NULL)",

            // Program 10b: College Placement Registration (ArrayList & HashMap)
            "CREATE TABLE IF NOT EXISTS placement_students (" +
                "usn TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "branch TEXT NOT NULL, " +
                "cgpa REAL NOT NULL)"
        };

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            for (String ddl : tables) {
                st.execute(ddl);
            }
            System.out.println("SQLite JDBC initialized: " + DB_PATH + " (13 tables ready)");
        }
    }
}
