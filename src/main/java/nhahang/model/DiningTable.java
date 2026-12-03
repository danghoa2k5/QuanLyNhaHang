/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.model;

public class DiningTable {
    private int id;
    private String name;
    private String area;
    private int seats;
    private String status;

    public DiningTable() {}

    public DiningTable(int id, String name, String area, int seats, String status) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.seats = seats;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

   public boolean isFree() {
        return "TRONG".equalsIgnoreCase(status);
    }

    public String getStatusText() {
        return isFree() ? "Trống" : "Có khách";
    }

    @Override
    public String toString() {
        return name + " (" + area + " - " + seats + " ghế)";
    }
}