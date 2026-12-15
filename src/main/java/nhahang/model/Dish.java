/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.model;

/**
 *
 * @author Admiin
 */
public class Dish {
    public static final String DANG_BAN = "DANG_BAN";
    public static final String NGUNG_BAN = "NGUNG_BAN";

    private int id;
    private String code;
    private String name;
    private int categoryId;
    private String categoryName;
    private long price;
    private String status;
    private String image;

    public Dish(int id, String code, String name, int categoryId, String categoryName, long price, String status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getImage(){return image;}
    public void setImage(String image){this.image=image;}

    /** Chuyển mã trạng thái sang chữ tiếng Việt để hiển thị. */
    public String getStatusText() { return DANG_BAN.equals(status) ? "Đang bán" : "Ngừng bán"; }

    @Override
    public String toString() { return code + " - " + name; }
}