
import java.sql.*;

public class Database {

    // DATABASE CONFIGURATION

    private static final String DB_NAME = "library_management";

    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/";

    private static final String DB_URL =
            SERVER_URL + DB_NAME;

    private static final String DB_USER = "root";

    // MySQL root password
    private static final String DB_PASSWORD = "root";


    // CREATE DATABASE AND TABLES

    public static void initialize() {

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create database if it does not exist
            try (Connection con = DriverManager.getConnection(
                    SERVER_URL, DB_USER, DB_PASSWORD);

                 Statement stmt = con.createStatement()) {

                stmt.executeUpdate(
                        "CREATE DATABASE IF NOT EXISTS " + DB_NAME
                );
            }

            // Connect to the database
            try (Connection con = getConnection();
                 Statement stmt = con.createStatement()) {

                // 1. USERS TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS users (" +
                                "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "username VARCHAR(50) NOT NULL UNIQUE, " +
                                "password_hash VARCHAR(255) NOT NULL, " +
                                "role ENUM('ADMIN','LIBRARIAN') DEFAULT 'LIBRARIAN'" +
                                ")"
                );


                // 2. CATEGORIES TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS categories (" +
                                "category_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "category_name VARCHAR(100) NOT NULL UNIQUE" +
                                ")"
                );


                // 3. BOOKS TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS books (" +
                                "book_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "title VARCHAR(200) NOT NULL, " +
                                "author VARCHAR(150) NOT NULL, " +
                                "category_id INT, " +
                                "isbn VARCHAR(20) UNIQUE, " +
                                "total_copies INT NOT NULL DEFAULT 1, " +
                                "rack_number VARCHAR(30), " +

                                "FOREIGN KEY (category_id) " +
                                "REFERENCES categories(category_id), " +

                                "CHECK (total_copies >= 0)" +
                                ")"
                );


                // 4. MEMBERS TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS members (" +
                                "member_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "member_code VARCHAR(20) UNIQUE, " +
                                "name VARCHAR(150) NOT NULL, " +
                                "email VARCHAR(150) UNIQUE, " +
                                "phone VARCHAR(15), " +
                                "membership_type VARCHAR(50), " +
                                "department VARCHAR(100), " +
                                "id_card_path VARCHAR(255), " +
                                "registration_date DATE NOT NULL, " +
                                "status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE'" +
                                ")"
                );


                // 5. ISSUED BOOKS TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS issued_books (" +
                                "issue_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "book_id INT NOT NULL, " +
                                "member_id INT NOT NULL, " +
                                "issue_date DATE NOT NULL, " +
                                "due_date DATE NOT NULL, " +
                                "return_date DATE, " +

                                "status ENUM('ISSUED','RETURNED') " +
                                "DEFAULT 'ISSUED', " +

                                "fine_rate_per_day DECIMAL(10,2) DEFAULT 10.00, " +

                                "FOREIGN KEY (book_id) " +
                                "REFERENCES books(book_id), " +

                                "FOREIGN KEY (member_id) " +
                                "REFERENCES members(member_id), " +

                                "CHECK (fine_rate_per_day >= 0)" +
                                ")"
                );


                // 6. RENEWAL HISTORY TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS renewal_history (" +
                                "renewal_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "issue_id INT NOT NULL, " +
                                "old_due_date DATE NOT NULL, " +
                                "new_due_date DATE NOT NULL, " +
                                "renewed_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +

                                "FOREIGN KEY (issue_id) " +
                                "REFERENCES issued_books(issue_id)" +
                                ")"
                );


                // 7. FINE PAYMENTS TABLE
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS fine_payments (" +
                                "payment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "issue_id INT NOT NULL, " +
                                "amount_paid DECIMAL(10,2) NOT NULL, " +
                                "payment_date DATE NOT NULL, " +

                                "FOREIGN KEY (issue_id) " +
                                "REFERENCES issued_books(issue_id), " +

                                "CHECK (amount_paid > 0)" +
                                ")"
                );
            }

            // Insert default categories
            insertDefaultCategories();

            System.out.println("Database initialized successfully!");

        } catch (ClassNotFoundException e) {

            System.out.println(
                    "MySQL JDBC Driver not found. Add MySQL Connector/J."
            );

            e.printStackTrace();

        } catch (SQLException e) {

            System.out.println("Database initialization failed!");

            e.printStackTrace();
        }
    }


    // DATABASE CONNECTION

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                DB_URL,
                DB_USER,
                DB_PASSWORD
        );
    }


    // INSERT DEFAULT CATEGORIES

    private static void insertDefaultCategories() throws SQLException {

        String sql =
                "INSERT IGNORE INTO categories (category_name) VALUES (?)";

        String[] categories = {
                "Computer Science",
                "Mathematics",
                "Science",
                "Literature"
        };

        try (Connection con = getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            for (String category : categories) {

                pstmt.setString(1, category);

                pstmt.executeUpdate();
            }
        }
    }
}
