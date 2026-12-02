package nhahang.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import nhahang.db.DatabaseConnection;
import nhahang.model.DiningTable;

public class TableManager {
    public List<String> getAreas() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM areas ORDER BY id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("name"));
        }
        return list;
    }

    public List<DiningTable> getAll(String area) throws SQLException {
        List<DiningTable> list = new ArrayList<>();
        String sql = (area == null || area.isEmpty())
                ? "SELECT t.*, a.name AS area_name FROM dining_tables t JOIN areas a ON t.area_id = a.id ORDER BY t.id"
                : "SELECT t.*, a.name AS area_name FROM dining_tables t JOIN areas a ON t.area_id = a.id WHERE a.name = ? ORDER BY t.id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (area != null && !area.isEmpty()) ps.setString(1, area);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DiningTable(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("area_name"),
                            rs.getInt("seats"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }
}