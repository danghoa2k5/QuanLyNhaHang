/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import nhahang.db.DatabaseConnection;

/**
 * Lớp xử lý truy vấn THỐNG KÊ DOANH THU & MÓN BÁN CHẠY (Phần 8).
 */
public class ReportManager {

    /**
     * Lấy tổng quan trong khoảng ngày (chỉ tính hóa đơn 'Đã thanh toán').
     * Trả về mảng 3 phần tử: [0] Số hóa đơn, [1] Tổng doanh thu, [2] Trung bình mỗi đơn.
     */
    public long[] getSummary(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(*) AS so_don, COALESCE(SUM(total_amount), 0) AS tong_tien "
                + "FROM invoices WHERE status = 'Đã thanh toán' "
                + "AND COALESCE(paid_at, created_at) >= ? AND COALESCE(paid_at, created_at) < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long soDon = rs.getLong("so_don");
                    long tongTien = Math.round(rs.getDouble("tong_tien"));
                    long trungBinh = soDon > 0 ? Math.round((double) tongTien / soDon) : 0;
                    return new long[]{soDon, tongTien, trungBinh};
                }
            }
        }
        return new long[]{0, 0, 0};
    }

    /**
     * Thống kê doanh thu theo từng ngày.
     * Mỗi phần tử Object[]: [0] Ngày (dd/MM), [1] Số đơn (int), [2] Doanh thu (long).
     */
    public List<Object[]> getDailyRevenue(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT DATE(COALESCE(paid_at, created_at)) AS ngay, "
                + "COUNT(*) AS so_don, COALESCE(SUM(total_amount), 0) AS doanh_thu "
                + "FROM invoices WHERE status = 'Đã thanh toán' "
                + "AND COALESCE(paid_at, created_at) >= ? AND COALESCE(paid_at, created_at) < ? "
                + "GROUP BY DATE(COALESCE(paid_at, created_at)) "
                + "ORDER BY ngay ASC";
        List<Object[]> list = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate d = rs.getDate("ngay").toLocalDate();
                    list.add(new Object[]{
                        d.format(fmt),
                        rs.getInt("so_don"),
                        Math.round(rs.getDouble("doanh_thu"))
                    });
                }
            }
        }
        return list;
    }

    /**
     * Thống kê Top món bán chạy nhất trong khoảng ngày.
     * Mỗi phần tử Object[]: [0] Tên món (String), [1] Số lượng bán (int), [2] Doanh thu (long).
     */
    public List<Object[]> getTopDishes(LocalDate from, LocalDate to, int limit) throws SQLException {
        String sql = "SELECT d.name AS ten_mon, SUM(dtl.quantity) AS tong_sl, "
                + "COALESCE(SUM(dtl.quantity * dtl.unit_price), 0) AS doanh_thu "
                + "FROM invoice_details dtl "
                + "JOIN invoices i ON dtl.invoice_id = i.id "
                + "JOIN dishes d ON dtl.dish_id = d.id "
                + "WHERE i.status = 'Đã thanh toán' "
                + "AND COALESCE(i.paid_at, i.created_at) >= ? AND COALESCE(i.paid_at, i.created_at) < ? "
                + "GROUP BY d.id, d.name "
                + "ORDER BY tong_sl DESC, doanh_thu DESC LIMIT ?";
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("ten_mon"),
                        rs.getInt("tong_sl"),
                        Math.round(rs.getDouble("doanh_thu"))
                    });
                }
            }
        }
        return list;
    }
}

