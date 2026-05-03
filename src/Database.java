import java.sql.*;

class Database {
    public static Connection connection;

    public static void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost/car_rental?serverTimezone=EST", "root", "database28");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}