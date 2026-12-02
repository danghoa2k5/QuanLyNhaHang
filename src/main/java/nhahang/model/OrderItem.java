/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.model;

/**
 * Lớp dữ liệu: Chi tiết hóa đơn (bảng order_items).
 */
public class OrderItem {
    private int id;
    private int orderId;
    private int dishId;
    private String dishName;
    private int quantity;
    private long unitPrice;

    public OrderItem(int id, int orderId, int dishId, String dishName, int quantity, long unitPrice) {
        this.id = id;
        this.orderId = orderId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public int getQuantity() { return quantity; }
    public long getUnitPrice() { return unitPrice; }

    /** Thành tiền = số lượng x đơn giá. */
    public long getAmount() { return quantity * unitPrice; }
}
    