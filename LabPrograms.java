import db.DBConnection;
import transaction.Account;
import reports.TransactionReport;

import java.io.*;
import java.sql.*;
import java.util.*;

public class LabPrograms {

    // =========================================================================
    // PROGRAM 1: Class Student (USN, Name, accept, display, multiple objects)
    // =========================================================================
    static class Student {
        String usn;
        String name;

        void acceptDetails(String usn, String name) {
            this.usn = usn;
            this.name = name;
        }

        String displayDetails() {
            return "USN: " + usn + " | Name: " + name;
        }
    }

    public static String runProgram1(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "add");
        StringBuilder out = new StringBuilder();

        try (Connection con = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                String u1 = p.getOrDefault("usn1", "").trim();
                String n1 = p.getOrDefault("name1", "").trim();
                String u2 = p.getOrDefault("usn2", "").trim();
                String n2 = p.getOrDefault("name2", "").trim();

                boolean addedAny = false;
                String sql = "INSERT OR REPLACE INTO students (usn, name) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    if (!u1.isEmpty() && !n1.isEmpty()) {
                        Student s1 = new Student();
                        s1.acceptDetails(u1, n1);
                        ps.setString(1, s1.usn);
                        ps.setString(2, s1.name);
                        ps.executeUpdate();
                        out.append("[JDBC INSERT] Saved Student 1 -> ").append(s1.displayDetails()).append("\n");
                        addedAny = true;
                    }
                    if (!u2.isEmpty() && !n2.isEmpty()) {
                        Student s2 = new Student();
                        s2.acceptDetails(u2, n2);
                        ps.setString(1, s2.usn);
                        ps.setString(2, s2.name);
                        ps.executeUpdate();
                        out.append("[JDBC INSERT] Saved Student 2 -> ").append(s2.displayDetails()).append("\n");
                        addedAny = true;
                    }
                }
                if (!addedAny) {
                    out.append("Notice: Enter both USN and Name for at least one student to insert.\n");
                }
            }

            out.append("\n--- All Student Objects (Fetched via SQLite JDBC) ---\n");
            List<Student> list = new ArrayList<>();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT usn, name FROM students ORDER BY usn")) {
                while (rs.next()) {
                    Student s = new Student();
                    s.acceptDetails(rs.getString("usn"), rs.getString("name"));
                    list.add(s);
                }
            }
            if (list.isEmpty()) {
                out.append("No students found in database.\n");
            } else {
                int i = 1;
                for (Student s : list) {
                    out.append(i++).append(". ").append(s.displayDetails()).append("\n");
                }
            }
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 2: Class Book (Constructor, overloaded search, costlier, static)
    // =========================================================================
    static class Book {
        int bookId;
        String title;
        String author;
        double price;
        static int totalBooks = 0;

        Book(int bookId, String title, String author, double price) {
            this.bookId = bookId;
            this.title = title;
            this.author = author;
            this.price = price;
            totalBooks++;
        }

        String displayBookInfo() {
            return "ID: " + bookId + " | Title: " + title + " | Author: " + author + " | Price: Rs. " + price;
        }

        boolean search(int id) {
            return this.bookId == id;
        }

        boolean search(String searchTitle) {
            return this.title.equalsIgnoreCase(searchTitle);
        }

        Book getCostlierBook(Book other) {
            return (this.price >= other.price) ? this : other;
        }
    }

    public static String runProgram2(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "add");
        StringBuilder out = new StringBuilder();

        try (Connection con = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                int id = Integer.parseInt(p.getOrDefault("bookId", "").trim());
                String title = p.getOrDefault("title", "").trim();
                String author = p.getOrDefault("author", "").trim();
                double price = Double.parseDouble(p.getOrDefault("price", "").trim());
                if (title.isEmpty() || author.isEmpty()) {
                    throw new IllegalArgumentException("Book Title and Author are required.");
                }

                String sql = "INSERT OR REPLACE INTO books (book_id, title, author, price) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.setString(2, title);
                    ps.setString(3, author);
                    ps.setDouble(4, price);
                    ps.executeUpdate();
                }
                out.append("[JDBC INSERT] Book saved successfully.\n\n");
            }

            Book.totalBooks = 0;
            List<Book> books = new ArrayList<>();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT book_id, title, author, price FROM books ORDER BY book_id")) {
                while (rs.next()) {
                    books.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getDouble("price")
                    ));
                }
            }

            if ("searchById".equals(action)) {
                int sid = Integer.parseInt(p.getOrDefault("searchId", "").trim());
                out.append("Searching via overloaded search(int bookId = ").append(sid).append("):\n");
                boolean found = false;
                for (Book b : books) {
                    if (b.search(sid)) {
                        out.append("FOUND -> ").append(b.displayBookInfo()).append("\n");
                        found = true;
                    }
                }
                if (!found) out.append("No book found with ID ").append(sid).append("\n");
            } else if ("searchByTitle".equals(action)) {
                String stitle = p.getOrDefault("searchTitle", "").trim();
                out.append("Searching via overloaded search(String title = \"").append(stitle).append("\"):\n");
                boolean found = false;
                for (Book b : books) {
                    if (b.search(stitle)) {
                        out.append("FOUND -> ").append(b.displayBookInfo()).append("\n");
                        found = true;
                    }
                }
                if (!found) out.append("No book found with Title \"").append(stitle).append("\"\n");
            } else if ("compare".equals(action)) {
                int id1 = Integer.parseInt(p.getOrDefault("cmpId1", "").trim());
                int id2 = Integer.parseInt(p.getOrDefault("cmpId2", "").trim());
                Book b1 = null, b2 = null;
                for (Book b : books) {
                    if (b.search(id1)) b1 = b;
                    if (b.search(id2)) b2 = b;
                }
                if (b1 == null || b2 == null) {
                    out.append("Error: Both Book IDs must exist in DB to compare.\n");
                } else {
                    Book costlier = b1.getCostlierBook(b2);
                    out.append("Book 1: ").append(b1.displayBookInfo()).append("\n");
                    out.append("Book 2: ").append(b2.displayBookInfo()).append("\n");
                    out.append("Costlier Book -> ").append(costlier.displayBookInfo()).append("\n");
                }
            }

            out.append("\n--- All Books in Database ---\n");
            if (books.isEmpty()) {
                out.append("No books added yet.\n");
            } else {
                for (Book b : books) {
                    out.append(b.displayBookInfo()).append("\n");
                }
            }
            out.append("Total Books Created (static Book.totalBooks): ").append(Book.totalBooks).append("\n");
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 3a: Abstract Class EnergySource & Dynamic Method Dispatch
    // =========================================================================
    static abstract class EnergySource {
        String sourceId;
        String sourceName;
        double energyGenerated;

        EnergySource(String sourceId, String sourceName, double energyGenerated) {
            this.sourceId = sourceId;
            this.sourceName = sourceName;
            this.energyGenerated = energyGenerated;
        }

        abstract double calculateEfficiency();

        String displayDetails() {
            return "ID: " + sourceId + " | Name: " + sourceName +
                   " | Energy: " + energyGenerated + " kWh | Efficiency: " +
                   String.format("%.2f%%", calculateEfficiency());
        }
    }

    static class SolarEnergy extends EnergySource {
        SolarEnergy(String id, String name, double energy) {
            super(id, name, energy);
        }

        @Override
        double calculateEfficiency() {
            return (energyGenerated / 5000.0) * 100.0;
        }
    }

    static class WindEnergy extends EnergySource {
        WindEnergy(String id, String name, double energy) {
            super(id, name, energy);
        }

        @Override
        double calculateEfficiency() {
            return (energyGenerated / 8000.0) * 100.0;
        }
    }

    public static String runProgram3a(Map<String, String> p) throws SQLException {
        String id = p.getOrDefault("sourceId", "").trim();
        String name = p.getOrDefault("sourceName", "").trim();
        String type = p.getOrDefault("sourceType", "Solar").trim();
        double energy = Double.parseDouble(p.getOrDefault("energyKwh", "").trim());

        if (id.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Source ID and Source Name are required.");
        }

        EnergySource ref;
        if ("Solar".equalsIgnoreCase(type)) {
            ref = new SolarEnergy(id, name, energy);
        } else {
            ref = new WindEnergy(id, name, energy);
        }
        double efficiency = ref.calculateEfficiency();

        StringBuilder out = new StringBuilder();
        out.append("[Dynamic Method Dispatch via EnergySource Reference]\n");
        out.append("Runtime Class: ").append(ref.getClass().getSimpleName()).append("\n");
        out.append(ref.displayDetails()).append("\n\n");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT OR REPLACE INTO energy_sources (source_id, source_name, source_type, energy_kwh, efficiency) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, type);
                ps.setDouble(4, energy);
                ps.setDouble(5, efficiency);
                ps.executeUpdate();
            }

            out.append("--- Saved Energy Sources (SQLite JDBC) ---\n");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM energy_sources")) {
                while (rs.next()) {
                    out.append(String.format("%s | %s (%s) | %.2f kWh | Eff: %.2f%%\n",
                            rs.getString("source_id"), rs.getString("source_name"),
                            rs.getString("source_type"), rs.getDouble("energy_kwh"),
                            rs.getDouble("efficiency")));
                }
            }
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 3b: Interface ParkingCharge & Runtime Polymorphism
    // =========================================================================
    interface ParkingCharge {
        double calculateCharge();
        String displayParkingDetails();
    }

    static class VehicleParking {
        String vehicleNumber;
        String vehicleType;
        int parkingHours;

        VehicleParking(String vehicleNumber, String vehicleType, int parkingHours) {
            this.vehicleNumber = vehicleNumber;
            this.vehicleType = vehicleType;
            this.parkingHours = parkingHours;
        }
    }

    static class TwoWheeler extends VehicleParking implements ParkingCharge {
        TwoWheeler(String number, int hours) {
            super(number, "Two Wheeler", hours);
        }

        @Override
        public double calculateCharge() {
            if (parkingHours <= 0) return 0;
            if (parkingHours <= 2) return parkingHours * 20.0;
            return (2 * 20.0) + ((parkingHours - 2) * 10.0);
        }

        @Override
        public String displayParkingDetails() {
            return "Vehicle: " + vehicleNumber + " | Type: " + vehicleType +
                   " | Hours: " + parkingHours + " | Total Charge: Rs. " + calculateCharge();
        }
    }

    static class FourWheeler extends VehicleParking implements ParkingCharge {
        FourWheeler(String number, int hours) {
            super(number, "Four Wheeler", hours);
        }

        @Override
        public double calculateCharge() {
            if (parkingHours <= 0) return 0;
            if (parkingHours <= 2) return parkingHours * 50.0;
            return (2 * 50.0) + ((parkingHours - 2) * 30.0);
        }

        @Override
        public String displayParkingDetails() {
            return "Vehicle: " + vehicleNumber + " | Type: " + vehicleType +
                   " | Hours: " + parkingHours + " | Total Charge: Rs. " + calculateCharge();
        }
    }

    public static String runProgram3b(Map<String, String> p) throws SQLException {
        String vNo = p.getOrDefault("vehicleNo", "").trim();
        String vType = p.getOrDefault("vehicleType", "TwoWheeler").trim();
        int hours = Integer.parseInt(p.getOrDefault("hours", "").trim());

        if (vNo.isEmpty()) {
            throw new IllegalArgumentException("Vehicle Number is required.");
        }

        ParkingCharge ref;
        if ("TwoWheeler".equalsIgnoreCase(vType)) {
            ref = new TwoWheeler(vNo, hours);
        } else {
            ref = new FourWheeler(vNo, hours);
        }
        double charge = ref.calculateCharge();

        StringBuilder out = new StringBuilder();
        out.append("[Runtime Polymorphism via ParkingCharge Interface Reference]\n");
        out.append(ref.displayParkingDetails()).append("\n\n");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO parking_records (vehicle_no, vehicle_type, hours, charge) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, vNo);
                ps.setString(2, vType);
                ps.setInt(3, hours);
                ps.setDouble(4, charge);
                ps.executeUpdate();
            }

            out.append("--- Parking History (SQLite JDBC) ---\n");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM parking_records ORDER BY id DESC LIMIT 10")) {
                while (rs.next()) {
                    out.append(String.format("#%d | %s | %s | %d hrs | Rs. %.2f\n",
                            rs.getInt("id"), rs.getString("vehicle_no"),
                            rs.getString("vehicle_type"), rs.getInt("hours"),
                            rs.getDouble("charge")));
                }
            }
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 4: Packages (transaction.Account & reports.TransactionReport)
    // =========================================================================
    public static String runProgram4(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "report");
        String accNo = p.getOrDefault("accountNo", "").trim();
        String amtStr = p.getOrDefault("amount", "0").trim();
        double amount = amtStr.isEmpty() ? 0 : Double.parseDouble(amtStr);

        Account account = new Account(accNo, amount);
        TransactionReport report = new TransactionReport();

        StringBuilder out = new StringBuilder();
        if ("create".equals(action)) {
            out.append(account.createAccount()).append("\n\n");
        } else if ("deposit".equals(action)) {
            out.append(account.deposit(amount)).append("\n\n");
        } else if ("withdraw".equals(action)) {
            out.append(account.withdraw(amount)).append("\n\n");
        }
        out.append(report.generateReport(accNo));
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 5: Railway Reservation (Custom Exception, Multiple Catch, Finally)
    // =========================================================================
    static class SeatAlreadyBookedException extends Exception {
        SeatAlreadyBookedException(String message) {
            super(message);
        }
    }

    static class Reservation {
        String reserveSeat(String seatInput, String passengerName) {
            StringBuilder log = new StringBuilder();
            try {
                int seatNo = Integer.parseInt(seatInput.trim());

                if (seatNo < 1 || seatNo > 60) {
                    throw new IllegalArgumentException("Invalid seat number (" + seatNo + "). Valid range is 1 to 60.");
                }
                if (passengerName == null || passengerName.trim().isEmpty()) {
                    throw new IllegalArgumentException("Passenger name cannot be empty.");
                }

                try (Connection con = DBConnection.getConnection()) {
                    String checkSql = "SELECT passenger_name FROM railway_reservations WHERE seat_no = ?";
                    try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                        ps.setInt(1, seatNo);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                throw new SeatAlreadyBookedException(
                                        "Seat " + seatNo + " is already booked by " + rs.getString("passenger_name") + "!");
                            }
                        }
                    }

                    String insertSql = "INSERT INTO railway_reservations (seat_no, passenger_name, status) VALUES (?, ?, 'BOOKED')";
                    try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                        ps.setInt(1, seatNo);
                        ps.setString(2, passengerName.trim());
                        ps.executeUpdate();
                    }
                    log.append("SUCCESS: Seat ").append(seatNo).append(" reserved for ").append(passengerName.trim()).append(".\n");
                }
            } catch (NumberFormatException e) {
                log.append("[CATCH - NumberFormatException] Incorrect user input! Seat number must be an integer.\n");
            } catch (IllegalArgumentException e) {
                log.append("[CATCH - IllegalArgumentException] ").append(e.getMessage()).append("\n");
            } catch (SeatAlreadyBookedException e) {
                log.append("[CATCH - Custom SeatAlreadyBookedException] ").append(e.getMessage()).append("\n");
            } catch (SQLException e) {
                log.append("[CATCH - SQLException] Database error: ").append(e.getMessage()).append("\n");
            } finally {
                log.append("[FINALLY BLOCK] Railway reservation transaction completion status: FINISHED.\n");
            }
            return log.toString();
        }
    }

    public static String runProgram5(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "reserve");
        StringBuilder out = new StringBuilder();

        if ("reset".equals(action)) {
            try (Connection con = DBConnection.getConnection();
                 Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM railway_reservations");
            }
            out.append("All railway seat bookings cleared.\n");
        } else if ("reserve".equals(action)) {
            Reservation r = new Reservation();
            out.append(r.reserveSeat(p.getOrDefault("seatNo", ""), p.getOrDefault("passengerName", "")));
        }

        out.append("\n--- Booked Seats in Railway DB (SQLite JDBC) ---\n");
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT seat_no, passenger_name, status FROM railway_reservations ORDER BY seat_no")) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                out.append("Seat #").append(rs.getInt("seat_no"))
                   .append(" | Passenger: ").append(rs.getString("passenger_name"))
                   .append(" | Status: ").append(rs.getString("status")).append("\n");
            }
            if (!any) out.append("No seats booked yet.\n");
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 6: String Operations on Student Email Address
    // =========================================================================
    public static String runProgram6(Map<String, String> p) throws SQLException {
        String rawEmail = p.getOrDefault("email1", "");
        String prefix = p.getOrDefault("prefix", "1bm").trim();
        String seq = p.getOrDefault("containsSeq", "cse").trim();
        String email2 = p.getOrDefault("email2", "").trim();

        String trimmed = rawEmail.trim();
        int atIndex = trimmed.indexOf('@');
        String username = (atIndex > 0) ? trimmed.substring(0, atIndex) : "(No '@' found)";
        String domain = (atIndex > 0 && atIndex < trimmed.length() - 1) ? trimmed.substring(atIndex + 1) : "(Invalid domain)";
        boolean isBmsce = domain.equalsIgnoreCase("bmsce.ac.in");
        String lower = trimmed.toLowerCase();
        boolean starts = lower.startsWith(prefix.toLowerCase());
        boolean ends = lower.endsWith("bmsce.ac.in");
        String replaced = lower.replace("bmsce.ac.in", "cse.bmsce.ac.in");
        boolean contains = lower.contains(seq.toLowerCase());
        boolean sameIgnoreCase = trimmed.equalsIgnoreCase(email2);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO email_analysis_logs (raw_email, username, domain, is_bmsce, updated_email) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, trimmed);
                ps.setString(2, username);
                ps.setString(3, domain);
                ps.setInt(4, isBmsce ? 1 : 0);
                ps.setString(5, replaced);
                ps.executeUpdate();
            }
        }

        StringBuilder out = new StringBuilder();
        out.append("=== STUDENT EMAIL STRING OPERATIONS ===\n");
        out.append("Raw Input             : \"").append(rawEmail).append("\"\n");
        out.append("1. Length (raw)       : ").append(rawEmail.length()).append(" characters\n");
        out.append("2. Trimmed Email      : \"").append(trimmed).append("\" (length: ").append(trimmed.length()).append(")\n");
        out.append("3. Username           : ").append(username).append("\n");
        out.append("4. Domain             : ").append(domain)
           .append(" -> Belongs to BMSCE? ").append(isBmsce ? "YES (Valid)" : "NO (Invalid)").append("\n");
        out.append("5. Lowercase          : ").append(lower).append("\n");
        out.append("6. Starts with '").append(prefix).append("' : ").append(starts ? "YES" : "NO").append("\n");
        out.append("7. Ends with 'bmsce.ac.in' : ").append(ends ? "YES" : "NO").append("\n");
        out.append("8. Replaced Domain    : ").append(replaced).append("\n");
        out.append("9. Contains '").append(seq).append("'     : ").append(contains ? "YES" : "NO").append("\n");
        out.append("10. Equals '").append(email2).append("' (ignore case) : ")
           .append(sameIgnoreCase ? "IDENTICAL" : "DIFFERENT").append("\n");
        out.append("\n[JDBC INSERT] Analysis logged to table 'email_analysis_logs'.\n");
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 7: Multithreading & Synchronization (Bus Reservation System)
    // =========================================================================
    static class BusReservation {
        private int availableSeats = 1;

        void bookSeatUnsafe(String customer, int seatNo, StringBuffer log, List<String[]> records) {
            if (availableSeats > 0) {
                log.append("[UNSAFE] ").append(customer).append(" sees Seat #").append(seatNo).append(" is AVAILABLE.\n");
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                availableSeats--;
                String status = "BOOKED (Remaining: " + availableSeats + ")";
                log.append("[UNSAFE] ").append(customer).append(" -> ").append(status).append("\n");
                synchronized (records) { records.add(new String[]{customer, "UNSAFE_RACE", status}); }
            } else {
                String status = "FAILED (Seat Full)";
                log.append("[UNSAFE] ").append(customer).append(" -> ").append(status).append("\n");
                synchronized (records) { records.add(new String[]{customer, "UNSAFE_RACE", status}); }
            }
        }

        synchronized void bookSeatSafe(String customer, int seatNo, StringBuffer log, List<String[]> records) {
            if (availableSeats > 0) {
                log.append("[SYNC]   ").append(customer).append(" sees Seat #").append(seatNo).append(" is AVAILABLE.\n");
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                availableSeats--;
                String status = "BOOKED SAFELY (Remaining: " + availableSeats + ")";
                log.append("[SYNC]   ").append(customer).append(" -> ").append(status).append("\n");
                records.add(new String[]{customer, "SYNCHRONIZED", status});
            } else {
                String status = "REJECTED SAFELY (Already Booked)";
                log.append("[SYNC]   ").append(customer).append(" -> ").append(status).append("\n");
                records.add(new String[]{customer, "SYNCHRONIZED", status});
            }
        }
    }

    public static String runProgram7(Map<String, String> p) throws SQLException {
        int seatNo = Integer.parseInt(p.getOrDefault("seatNo", "12").trim());
        String[] customers = p.getOrDefault("customers", "Aarav,Diya,Rohan").split(",");
        String mode = p.getOrDefault("mode", "both");

        StringBuffer log = new StringBuffer();
        List<String[]> dbRecords = new ArrayList<>();

        if ("unsafe".equals(mode) || "both".equals(mode)) {
            log.append("=== 1. WITHOUT SYNCHRONIZATION (Race Condition) ===\n");
            BusReservation unsafeBus = new BusReservation();
            List<Thread> threads = new ArrayList<>();
            for (String raw : customers) {
                String c = raw.trim();
                if (c.isEmpty()) continue;
                Thread t = new Thread(() -> unsafeBus.bookSeatUnsafe(c, seatNo, log, dbRecords));
                threads.add(t);
                t.start();
            }
            for (Thread t : threads) {
                try { t.join(); } catch (InterruptedException ignored) {}
            }
            log.append("Result: Multiple threads overbooked the same seat (negative remaining count)!\n\n");
        }

        if ("safe".equals(mode) || "both".equals(mode)) {
            log.append("=== 2. WITH SYNCHRONIZATION (Thread-Safe) ===\n");
            BusReservation safeBus = new BusReservation();
            List<Thread> threads = new ArrayList<>();
            for (String raw : customers) {
                String c = raw.trim();
                if (c.isEmpty()) continue;
                Thread t = new Thread(() -> safeBus.bookSeatSafe(c, seatNo, log, dbRecords));
                threads.add(t);
                t.start();
            }
            for (Thread t : threads) {
                try { t.join(); } catch (InterruptedException ignored) {}
            }
            log.append("Result: Exactly ONE thread booked Seat #").append(seatNo).append(" safely.\n");
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO bus_bookings (seat_no, customer_name, sync_mode, booking_status) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (String[] rec : dbRecords) {
                    ps.setInt(1, seatNo);
                    ps.setString(2, rec[0]);
                    ps.setString(3, rec[1]);
                    ps.setString(4, rec[2]);
                    ps.executeUpdate();
                }
            }
        }
        log.append("\n[JDBC INSERT] Logged ").append(dbRecords.size()).append(" thread booking events to 'bus_bookings'.\n");
        return log.toString();
    }

    // =========================================================================
    // PROGRAM 8: Enumerations & Autoboxing (Online Examination Result System)
    // =========================================================================
    enum Result {
        PASS, FAIL, ABSENT
    }

    static class ExamStudent {
        String usn;
        String name;
        Integer marks;
        Result status;

        ExamStudent(String usn, String name, int primitiveMarks) {
            this.usn = usn;
            this.name = name;
            this.marks = primitiveMarks; // Autoboxing: int -> Integer
            evaluateResult();
        }

        void evaluateResult() {
            int unboxedMarks = this.marks; // Unboxing: Integer -> int
            if (unboxedMarks == -1) {
                this.status = Result.ABSENT;
            } else if (unboxedMarks >= 40) {
                this.status = Result.PASS;
            } else {
                this.status = Result.FAIL;
            }
        }
    }

    public static String runProgram8(Map<String, String> p) throws SQLException {
        String usn = p.getOrDefault("usn", "").trim();
        String name = p.getOrDefault("name", "").trim();
        int rawMarks = Integer.parseInt(p.getOrDefault("marks", "").trim());

        if (usn.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Student USN and Name are required.");
        }

        ExamStudent es = new ExamStudent(usn, name, rawMarks);

        StringBuilder out = new StringBuilder();
        out.append("=== ONLINE EXAM RESULT (Enum + Autoboxing/Unboxing) ===\n");
        out.append("Autoboxed Wrapper Object : Integer.valueOf(").append(es.marks).append(")\n");
        out.append("Unboxed Primitive Value  : ").append(es.marks.intValue()).append("\n");
        out.append("Enum Result Status       : ").append(es.status).append("\n\n");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT OR REPLACE INTO exam_results (usn, name, marks, result_status) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, es.usn);
                ps.setString(2, es.name);
                ps.setInt(3, es.marks);
                ps.setString(4, es.status.name());
                ps.executeUpdate();
            }

            out.append("--- All Exam Results (SQLite JDBC) ---\n");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM exam_results ORDER BY usn")) {
                while (rs.next()) {
                    out.append(String.format("%s | %s | Marks: %d | Status: %s\n",
                            rs.getString("usn"), rs.getString("name"),
                            rs.getInt("marks"), rs.getString("result_status")));
                }
            }
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 9: Generics & BufferedReader (Hospital Patient Record System)
    // =========================================================================
    static class PatientRecord<T1, T2> {
        private final List<T1> ids = new ArrayList<>();
        private final List<T2> doctors = new ArrayList<>();

        void addRecord(T1 patientID, T2 doctorAssigned) {
            ids.add(patientID);
            doctors.add(doctorAssigned);
        }

        String displayRecord() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ids.size(); i++) {
                sb.append("Patient ID (").append(ids.get(i).getClass().getSimpleName()).append("): ")
                  .append(ids.get(i)).append(" | Doctor: ").append(doctors.get(i)).append("\n");
            }
            return sb.toString();
        }
    }

    public static String runProgram9(Map<String, String> p) throws SQLException, IOException {
        String rawInput = p.getOrDefault("alphaId", "") + "\n" +
                          p.getOrDefault("alphaDoctor", "") + "\n" +
                          p.getOrDefault("numId", "") + "\n" +
                          p.getOrDefault("numDoctor", "");

        BufferedReader br = new BufferedReader(new StringReader(rawInput));
        String l1 = br.readLine();
        String l2 = br.readLine();
        String l3 = br.readLine();
        String l4 = br.readLine();
        String alphaId = (l1 == null) ? "" : l1.trim();
        String alphaDoc = (l2 == null) ? "" : l2.trim();
        String numIdStr = (l3 == null) ? "" : l3.trim();
        String numDoc = (l4 == null) ? "" : l4.trim();

        PatientRecord<String, String> alphaRecord = new PatientRecord<>();
        PatientRecord<Integer, String> numRecord = new PatientRecord<>();

        StringBuilder out = new StringBuilder();
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO patient_records (record_type, patient_id, doctor_assigned) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (!alphaId.isEmpty() && !alphaDoc.isEmpty()) {
                    alphaRecord.addRecord(alphaId, alphaDoc);
                    ps.setString(1, "Alphanumeric<String,String>");
                    ps.setString(2, alphaId);
                    ps.setString(3, alphaDoc);
                    ps.executeUpdate();
                }
                if (!numIdStr.isEmpty() && !numDoc.isEmpty()) {
                    Integer parsedId = Integer.parseInt(numIdStr);
                    numRecord.addRecord(parsedId, numDoc);
                    ps.setString(1, "Numeric<Integer,String>");
                    ps.setString(2, String.valueOf(parsedId));
                    ps.setString(3, numDoc);
                    ps.executeUpdate();
                }
            }

            out.append("=== GENERIC PATIENT RECORD OUTPUT (Read via BufferedReader) ===\n");
            out.append("[PatientRecord<String, String>]\n").append(alphaRecord.displayRecord());
            out.append("[PatientRecord<Integer, String>]\n").append(numRecord.displayRecord());

            out.append("\n--- All Stored Patient Records (SQLite JDBC) ---\n");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM patient_records ORDER BY id DESC LIMIT 15")) {
                while (rs.next()) {
                    out.append(String.format("#%d | %-27s | ID: %-10s | Dr. %s\n",
                            rs.getInt("id"), rs.getString("record_type"),
                            rs.getString("patient_id"), rs.getString("doctor_assigned")));
                }
            }
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 10a: LinkedList (Bus Route Management System)
    // =========================================================================
    public static String runProgram10a(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "display");
        String stopName = p.getOrDefault("stopName", "").trim();
        String posStr = p.getOrDefault("position", "").trim();

        LinkedList<String> route = new LinkedList<>();
        StringBuilder out = new StringBuilder();

        try (Connection con = DBConnection.getConnection()) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT stop_name FROM bus_routes ORDER BY stop_order ASC")) {
                while (rs.next()) route.add(rs.getString("stop_name"));
            }

            boolean modified = false;
            switch (action) {
                case "addFirst":
                    if (stopName.isEmpty()) {
                        out.append("Error: Enter a Bus Stop Name first.\n");
                    } else {
                        route.addFirst(stopName);
                        out.append("Added '").append(stopName).append("' at the BEGINNING of the route.\n");
                        modified = true;
                    }
                    break;
                case "addLast":
                    if (stopName.isEmpty()) {
                        out.append("Error: Enter a Bus Stop Name first.\n");
                    } else {
                        route.addLast(stopName);
                        out.append("Added '").append(stopName).append("' at the END of the route.\n");
                        modified = true;
                    }
                    break;
                case "addAt":
                    if (stopName.isEmpty() || posStr.isEmpty()) {
                        out.append("Error: Enter both Bus Stop Name and Position.\n");
                    } else {
                        int pos = Integer.parseInt(posStr);
                        if (pos < 0 || pos > route.size()) {
                            out.append("Error: Invalid position ").append(pos).append(". Valid range: 0 to ").append(route.size()).append("\n");
                        } else {
                            route.add(pos, stopName);
                            out.append("Added '").append(stopName).append("' at position ").append(pos).append(".\n");
                            modified = true;
                        }
                    }
                    break;
                case "removeName":
                    if (route.remove(stopName)) {
                        out.append("Removed bus stop '").append(stopName).append("' successfully.\n");
                        modified = true;
                    } else {
                        out.append("Bus stop '").append(stopName).append("' NOT FOUND in the route.\n");
                    }
                    break;
                case "removePos":
                    if (posStr.isEmpty()) {
                        out.append("Error: Enter a Position to remove.\n");
                    } else {
                        int rpos = Integer.parseInt(posStr);
                        if (rpos < 0 || rpos >= route.size()) {
                            out.append("Error: Position ").append(rpos).append(" out of bounds.\n");
                        } else {
                            String removed = route.remove(rpos);
                            out.append("Removed stop '").append(removed).append("' from position ").append(rpos).append(".\n");
                            modified = true;
                        }
                    }
                    break;
                case "search":
                    int idx = route.indexOf(stopName);
                    if (idx != -1) {
                        out.append("FOUND: Bus stop '").append(stopName).append("' is at position ").append(idx).append(".\n");
                    } else {
                        out.append("NOT FOUND: Bus stop '").append(stopName).append("' is not in this route.\n");
                    }
                    break;
            }

            if (modified) {
                con.setAutoCommit(false);
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("DELETE FROM bus_routes");
                }
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO bus_routes (stop_order, stop_name) VALUES (?, ?)")) {
                    for (int i = 0; i < route.size(); i++) {
                        ps.setInt(1, i);
                        ps.setString(2, route.get(i));
                        ps.executeUpdate();
                    }
                }
                con.commit();
                con.setAutoCommit(true);
            }
        }

        out.append("\n--- Current Bus Route (LinkedList synced with SQLite JDBC) ---\n");
        if (route.isEmpty()) {
            out.append("(Route is empty)\n");
        } else {
            for (int i = 0; i < route.size(); i++) {
                out.append("[").append(i).append("] ").append(route.get(i));
                if (i < route.size() - 1) out.append("  -->  ");
            }
            out.append("\n");
        }
        return out.toString();
    }

    // =========================================================================
    // PROGRAM 10b: ArrayList, HashMap & Iterator (Placement Registration)
    // =========================================================================
    static class PlacementStudent {
        String usn, name, branch;
        double cgpa;

        PlacementStudent(String usn, String name, String branch, double cgpa) {
            this.usn = usn;
            this.name = name;
            this.branch = branch;
            this.cgpa = cgpa;
        }

        @Override
        public String toString() {
            return String.format("USN: %-12s | Name: %-15s | Branch: %-6s | CGPA: %.2f", usn, name, branch, cgpa);
        }
    }

    public static String runProgram10b(Map<String, String> p) throws SQLException {
        String action = p.getOrDefault("action", "display");
        String usn = p.getOrDefault("usn", "").trim();

        ArrayList<PlacementStudent> studentList = new ArrayList<>();
        HashMap<String, PlacementStudent> studentMap = new HashMap<>();
        StringBuilder out = new StringBuilder();

        try (Connection con = DBConnection.getConnection()) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT usn, name, branch, cgpa FROM placement_students ORDER BY usn")) {
                while (rs.next()) {
                    PlacementStudent ps = new PlacementStudent(
                            rs.getString("usn"), rs.getString("name"),
                            rs.getString("branch"), rs.getDouble("cgpa"));
                    studentList.add(ps);
                    studentMap.put(ps.usn, ps);
                }
            }

            if ("register".equals(action)) {
                String name = p.getOrDefault("name", "").trim();
                String branch = p.getOrDefault("branch", "").trim();
                double cgpa = Double.parseDouble(p.getOrDefault("cgpa", "").trim());
                if (usn.isEmpty() || name.isEmpty() || branch.isEmpty()) {
                    throw new IllegalArgumentException("USN, Name, Branch, and CGPA are all required.");
                }
                PlacementStudent psObj = new PlacementStudent(usn, name, branch, cgpa);

                String sql = "INSERT OR REPLACE INTO placement_students (usn, name, branch, cgpa) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setString(1, usn);
                    pst.setString(2, name);
                    pst.setString(3, branch);
                    pst.setDouble(4, cgpa);
                    pst.executeUpdate();
                }

                if (studentMap.containsKey(usn)) {
                    studentList.remove(studentMap.get(usn));
                }
                studentList.add(psObj);
                studentMap.put(usn, psObj);
                out.append("[REGISTERED] Added to ArrayList, HashMap, and SQLite DB: ").append(psObj).append("\n");

            } else if ("search".equals(action)) {
                PlacementStudent found = studentMap.get(usn);
                if (found != null) {
                    out.append("[HashMap O(1) Search] FOUND -> ").append(found).append("\n");
                } else {
                    out.append("[HashMap O(1) Search] No student found with USN: ").append(usn).append("\n");
                }

            } else if ("remove".equals(action)) {
                PlacementStudent removed = studentMap.remove(usn);
                if (removed != null) {
                    studentList.remove(removed);
                    try (PreparedStatement pst = con.prepareStatement("DELETE FROM placement_students WHERE usn = ?")) {
                        pst.setString(1, usn);
                        pst.executeUpdate();
                    }
                    out.append("[REMOVED] Deleted from HashMap, ArrayList, and SQLite DB: ").append(usn).append("\n");
                } else {
                    out.append("Record not found for USN: ").append(usn).append("\n");
                }
            }
        }

        out.append("\n--- All Registered Placement Students (Traversed via Iterator) ---\n");
        if (studentList.isEmpty()) {
            out.append("No students registered yet.\n");
        } else {
            Iterator<PlacementStudent> it = studentList.iterator();
            int count = 1;
            while (it.hasNext()) {
                out.append(count++).append(". ").append(it.next().toString()).append("\n");
            }
        }
        return out.toString();
    }
}
