/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // ===== THONG TIN KET NOI (sua lai neu may ban khac) =====
    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DATABASE = "quanly_nhahang";
    private static final String USER = "root";
    private static final String PASSWORD = "";   

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useUnicode=true&characterEncoding=UTF-8"
            + "&serverTimezone=Asia/Ho_Chi_Minh"
            + "&connectTimeout=3000";           

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


    public static String testConnection() {
        try (Connection conn = getConnection()) {
            return null;
        } catch (SQLException e) {
            return "Không kết nối được cơ sở dữ liệu '" + DATABASE + "' tại " + HOST + ":" + PORT + ".\n"
                    + "Hãy kiểm tra:\n"
                    + " 1. Đã bấm Start MySQL trong XAMPP Control Panel chưa?\n"
                    + " 2. Đã chạy file database/quanly_nhahang.sql trong phpMyAdmin chưa?\n"
                    + " 3. User/password trong DatabaseConnection.java có đúng không?\n\n"
                    + "Chi tiết lỗi: " + e.getMessage();
        }
    }
}