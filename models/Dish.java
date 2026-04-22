package models;

public class Dish {
    private int id;
    private String type;
    private String name;
    private double currentPrice;
    private String status;

    public Dish() {
    }

    public Dish(int id, String type, String name, double currentPrice, String status) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.currentPrice = currentPrice;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
