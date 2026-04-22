package models;

public class ComboDetail {
    private int comboId;
    private int dishId;
    private int quantity;
    private String note;

    public ComboDetail() {
    }

    public ComboDetail(int comboId, int dishId, int quantity, String note) {
        this.comboId = comboId;
        this.dishId = dishId;
        this.quantity = quantity;
        this.note = note;
    }

    public int getComboId() {
        return comboId;
    }

    public void setComboId(int comboId) {
        this.comboId = comboId;
    }

    public int getDishId() {
        return dishId;
    }

    public void setDishId(int dishId) {
        this.dishId = dishId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
