/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import nhahang.db.DatabaseConnection;
import nhahang.model.User;

/**
 * Lop xu ly logic dang nhap / phan quyen.
 */
public class UserManager {

    /**
     * Kiem tra dang nhap. Mat khau duoc so sanh duoi dang ma bam SHA-256 (khong luu mat khau goc).
     * @return User neu dung tai khoan, null neu sai
     */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, full_name, role FROM users WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"),
                            rs.getString("full_name"), rs.getString("role"));
                }
            }
        }
        return null;
    }

    /**
     * Dang ky tai khoan moi. Nguoi dang ky DAU TIEN (bang users dang trong) tu dong la ADMIN,
     * nhung nguoi sau la STAFF. Ten dang nhap trung -> MySQL bao loi UNIQUE
     * (SQLIntegrityConstraintViolationException).
     * @return quyen duoc cap: "ADMIN" hoac "STAFF"
     */
    public String register(String username, String password, String fullName) throws SQLException {
        // 1 cau lenh duy nhat: dem so tai khoan hien co, = 0 thi cap ADMIN
        String sql = "INSERT INTO users(username, password, full_name, role) "
                + "SELECT ?, SHA2(?, 256), ?, IF(COUNT(*) = 0, 'ADMIN', 'STAFF') FROM users";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, fullName);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT role FROM users WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getString("role");
                }
            }
        }
    }
}