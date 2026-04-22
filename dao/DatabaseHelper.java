package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {
    // Vui lòng sửa lại đường dẫn, username, password nếu hệ thống của bạn khác
    private static final String URL = "jdbc:mysql://localhost:3306/restaurant_db?useUnicode=true&characterEncoding=utf8";
    private static final String USER = "root";
    private static final String PASSWORD = "170205";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Tải driver thủ công đề phòng lỗi môi trường
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
        return conn;
    }
}
