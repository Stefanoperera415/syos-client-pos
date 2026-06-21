package org.example.domain.model;

public class CartItem {
    private final String itemCode;
    private final String itemName;
    private final int quantity;
    private final double unitPrice;

    public CartItem(String itemCode, String itemName, int quantity, double unitPrice) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getLineTotal() { return unitPrice * quantity; }
}
