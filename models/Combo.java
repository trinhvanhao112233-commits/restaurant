package models;

public class Combo {
    private int id;
    private String name;
    private String description;
    private double comboPrice;
    private String status;

    public Combo() {
    }

    public Combo(int id, String name, String description, double comboPrice, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.comboPrice = comboPrice;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getComboPrice() {
        return comboPrice;
    }

    public void setComboPrice(double comboPrice) {
        this.comboPrice = comboPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
