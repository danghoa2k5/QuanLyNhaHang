/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.model;

/**
 * Lop du lieu: Tai khoan nguoi dung (bang users).
 */
public class User {
    private int id;
    private String username;
    private String fullName;
    private String role; // ADMIN hoac STAFF

    public User(int id, String username, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }

    /** Kiem tra nguoi dung co phai quan tri vien khong. */
    public boolean isAdmin() { return "ADMIN".equals(role); }
}