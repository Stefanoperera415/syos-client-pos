package org.example.domain.model;

public class CartTotals {
    private final double subtotal;
    private final double discountAmount;
    private final double finalTotal;
    private final int totalQuantity;

    public CartTotals(double subtotal, double discountAmount, double finalTotal, int totalQuantity) {
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        this.totalQuantity = totalQuantity;
    }

    public double getSubtotal() { return subtotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getFinalTotal() { return finalTotal; }
    public int getTotalQuantity() { return totalQuantity; }
}
