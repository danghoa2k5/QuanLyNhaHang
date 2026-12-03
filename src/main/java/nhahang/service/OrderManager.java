package nhahang.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import nhahang.db.DatabaseConnection;
import nhahang.model.Order;
import nhahang.model.OrderItem;

/**
 * Lớp xử lý logic GIAO DỊCH trên bảng invoices và invoice_details.
 */
public class OrderManager {
    private static final String SELECT = "SELECT i.*, t.name AS table_name, u.full_name AS user_name "
            + "FROM invoices i JOIN dining_tables t ON i.table_id = t.id JOIN users u ON i.user_id = u.id ";

    private Order map(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp paid = rs.getTimestamp("paid_at");
        return new Order(rs.getInt("id"), rs.getInt("table_id"), rs.getString("table_name"),
                rs.getInt("user_id"), rs.getString("user_name"),
                created == null ? null : created.toLocalDateTime(),
                paid == null ? null : paid.toLocalDateTime(),
                rs.getDouble("discount_percent"), Math.round(rs.getDouble("total_amount")), rs.getString("status"));
    }

    /** Lấy hóa đơn đang phục vụ của 1 bàn (null nếu bàn trống). */
    public Order getOpenOrder(int tableId) throws SQLException {
        String sql = SELECT + "WHERE i.table_id = ? AND i.status IN ('Chưa thanh toán', 'DANG_PHUC_VU') ORDER BY i.id DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Mở bàn: tạo hóa đơn mới và đổi trạng thái bàn sang CO_KHACH. */
    public int openOrder(int tableId, int userId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE dining_tables SET status = 'CO_KHACH' WHERE id = ? AND status = 'TRONG'")) {
                    ps.setInt(1, tableId);
                    if (ps.executeUpdate() == 0) throw new IllegalStateException("Bàn này đã có khách.");
                }
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO invoices(table_id, user_id, status) VALUES (?, ?, 'Chưa thanh toán')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, tableId);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }
                conn.commit();
                return orderId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Lấy chi tiết các món trong hóa đơn. */
    public List<OrderItem> getItems(int orderId) throws SQLException {
        String sql = "SELECT dtl.*, d.name AS dish_name FROM invoice_details dtl JOIN dishes d ON dtl.dish_id = d.id "
                + "WHERE dtl.invoice_id = ? ORDER BY dtl.id";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(rs.getInt("id"), rs.getInt("invoice_id"), rs.getInt("dish_id"),
                            rs.getString("dish_name"), rs.getInt("quantity"), Math.round(rs.getDouble("unit_price"))));
                }
            }
        }
        return list;
    }

    /** Gọi món: thêm món vào invoice_details, trùng món tự cộng dồn số lượng. */
    public void addItem(int orderId, int dishId, int quantity) throws SQLException {
        String sql = "INSERT INTO invoice_details(invoice_id, dish_id, quantity, unit_price) "
                + "SELECT ?, id, ?, price FROM dishes WHERE id = ? AND status = 'DANG_BAN' "
                + "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, quantity);
            ps.setInt(3, dishId);
            if (ps.executeUpdate() == 0) throw new IllegalStateException("Món này đã ngừng bán.");
        }
    }

    /** Sửa số lượng 1 dòng chi tiết. */
    public void updateItemQuantity(int itemId, int quantity) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE invoice_details SET quantity = ? WHERE id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    /** Xóa 1 món khỏi hóa đơn. */
    public void removeItem(int itemId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM invoice_details WHERE id = ?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        }
    }

    /** Tính tổng tiền hàng (chưa giảm giá). */
    public static long subtotal(List<OrderItem> items) {
        long sum = 0;
        for (OrderItem i : items) sum += i.getAmount();
        return sum;
    }

    /** Tính tiền phải trả sau khi giảm giá (làm tròn đến đồng). */
    public static long applyDiscount(long subtotal, double discountPercent) {
        return Math.round(subtotal * (100 - discountPercent) / 100.0);
    }

    /** THANH TOÁN: chốt tổng tiền, ghi thời điểm thanh toán, trả bàn về Trống. */
    public long checkout(int orderId, double discountPercent) throws SQLException {
        List<OrderItem> items = getItems(orderId);
        if (items.isEmpty()) throw new IllegalStateException("Hóa đơn chưa có món nào.");
        long total = applyDiscount(subtotal(items), discountPercent);
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE invoices SET status = 'Đã thanh toán', paid_at = NOW(), discount_percent = ?, total_amount = ? "
                        + "WHERE id = ? AND status IN ('Chưa thanh toán', 'DANG_PHUC_VU')")) {
                    ps.setDouble(1, discountPercent);
                    ps.setLong(2, total);
                    ps.setInt(3, orderId);
                    if (ps.executeUpdate() == 0) throw new IllegalStateException("Hóa đơn đã được xử lý trước đó.");
                }
                freeTable(conn, orderId);
                conn.commit();
                return total;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Hủy hóa đơn: đánh dấu Đã hủy và trả bàn. */
    public void cancel(int orderId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE invoices SET status = 'Đã hủy', total_amount = 0 "
                        + "WHERE id = ? AND status IN ('Chưa thanh toán', 'DANG_PHUC_VU')")) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                freeTable(conn, orderId);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Chuyển khách sang bàn khác. */
    public void moveTable(int orderId, int oldTableId, int newTableId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE dining_tables SET status = 'CO_KHACH' WHERE id = ? AND status = 'TRONG'")) {
                    ps.setInt(1, newTableId);
                    if (ps.executeUpdate() == 0) throw new IllegalStateException("Bàn mới không còn trống.");
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE invoices SET table_id = ? WHERE id = ?")) {
                    ps.setInt(1, newTableId);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE dining_tables SET status = 'TRONG' WHERE id = ?")) {
                    ps.setInt(1, oldTableId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void freeTable(Connection conn, int orderId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE dining_tables SET status = 'TRONG' WHERE id = (SELECT table_id FROM invoices WHERE id = ?)")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    /** Tra cứu hóa đơn theo nhiều tiêu chí. */
    public List<Order> search(LocalDate from, LocalDate to, Integer tableId, String status, String staff) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (from != null)    { sql.append("AND i.created_at >= ? "); params.add(Timestamp.valueOf(from.atStartOfDay())); }
        if (to != null)      { sql.append("AND i.created_at < ? ");  params.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay())); }
        if (tableId != null) { sql.append("AND i.table_id = ? ");    params.add(tableId); }
        if (status != null)  { sql.append("AND i.status = ? ");      params.add(status); }
        if (staff != null && !staff.isBlank()) { sql.append("AND u.full_name LIKE ? "); params.add("%" + staff.trim() + "%"); }
        sql.append("ORDER BY i.id DESC");

        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public static LocalDateTime now() { return LocalDateTime.now(); }
}