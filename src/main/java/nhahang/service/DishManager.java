/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import nhahang.db.DatabaseConnection;
import nhahang.model.Dish;

/**
 * Lớp xử lý logic cho Món ăn (dữ liệu chính): thêm, sửa, xóa, tìm kiếm nâng cao.
 */
public class DishManager {
    private static final String SELECT = "SELECT d.*, c.name AS category_name "
            + "FROM dishes d JOIN categories c ON d.category_id = c.id ";

    /** Chuyển 1 dòng ResultSet thành đối tượng Dish. */
    private Dish map(ResultSet rs) throws SQLException {
        Dish d = new Dish(rs.getInt("id"), rs.getString("code"), rs.getString("name"),
                rs.getInt("category_id"), rs.getString("category_name"),
                rs.getLong("price"), rs.getString("status"));
        d.setImage(rs.getString("image"));
        return d;
    }

    /** Lấy toàn bộ món ăn. */
    public List<Dish> getAll() throws SQLException {
        return search(null, null, null, null, null);
    }

    /** Lấy các món đang bán (dùng cho màn hình Gọi món ở Phần 6). */
    public List<Dish> getAvailable() throws SQLException {
        return search(null, null, Dish.DANG_BAN, null, null);
    }

    /**
     * TÌM KIẾM NÂNG CAO theo nhiều tiêu chí. Tiêu chí nào null/rỗng thì bỏ qua.
     */
    public List<Dish> search(String keyword, Integer categoryId, String status,
                             Long minPrice, Long maxPrice) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (d.code LIKE ? OR d.name LIKE ?) ");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) { sql.append("AND d.category_id = ? "); params.add(categoryId); }
        if (status != null)     { sql.append("AND d.status = ? ");      params.add(status); }
        if (minPrice != null)   { sql.append("AND d.price >= ? ");      params.add(minPrice); }
        if (maxPrice != null)   { sql.append("AND d.price <= ? ");      params.add(maxPrice); }
        sql.append("ORDER BY d.code");

        List<Dish> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Thêm món mới (mã món không được trùng - ràng buộc UNIQUE). */
    public void add(Dish d) throws SQLException {
        String sql = "INSERT INTO dishes(code, name, category_id, price, status, image) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCode());
            ps.setString(2, d.getName());
            ps.setInt(3, d.getCategoryId());
            ps.setLong(4, d.getPrice());
            ps.setString(5, d.getStatus());
            ps.setString(6, d.getImage());
            ps.executeUpdate();
        }
    }

    /** Cập nhật món theo id. */
    public void update(Dish d) throws SQLException {
        String sql = "UPDATE dishes SET code = ?, name = ?, category_id = ?, price = ?, status = ?, image = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCode());
            ps.setString(2, d.getName());
            ps.setInt(3, d.getCategoryId());
            ps.setLong(4, d.getPrice());
            ps.setString(5, d.getStatus());
            ps.setString(6, d.getImage());
            ps.setInt(7, d.getId());
            ps.executeUpdate();
        }
    }

    /** Xóa món. Món đã từng có trong hóa đơn sẽ bị khóa ngoại chặn lại. */
    public void delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM dishes WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

