/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.model;

import java.time.LocalDateTime;

/**
 * Lớp dữ liệu: Hóa đơn (bảng orders) - giao dịch gọi món / thanh toán.
 */
public class Order {
    public static final String DANG_PHUC_VU = "DANG_PHUC_VU";
    public static final String DA_THANH_TOAN = "DA_THANH_TOAN";
    public static final String DA_HUY = "DA_HUY";

    private int id;
    private int tableId;
    private String tableName;
    private int userId;
    private String userName;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private double discount;
    private long total;
    private String status;

    public Order(int id, int tableId, String tableName, int userId, String userName,
                 LocalDateTime createdAt, LocalDateTime paidAt, double discount, long total, String status) {
        this.id = id;
        this.tableId = tableId;
        this.tableName = tableName;
        this.userId = userId;
        this.userName = userName;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
        this.discount = discount;
        this.total = total;
        this.status = status;
    }

    public int getId() { return id; }
    public int getTableId() { return tableId; }
    public String getTableName() { return tableName; }
    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public double getDiscount() { return discount; }
    public long getTotal() { return total; }
    public String getStatus() { return status; }

    public String getStatusText() {
        switch (status) {
            case DA_THANH_TOAN: return "Đã thanh toán";
            case DA_HUY: return "Đã hủy";
            default: return "Đang phục vụ";
        }
    }
}