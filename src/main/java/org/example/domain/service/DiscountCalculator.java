package org.example.domain.service;

import org.example.domain.model.CartItem;
import org.example.domain.model.CartTotals;
import org.example.domain.model.DiscountSettings;

import java.util.List;

public class DiscountCalculator {
    private static final int GLOBAL_DISCOUNT_MINIMUM_QUANTITY = 5;

    public CartTotals calculate(
            List<CartItem> items,
            DiscountSettings globalDiscount,
            DiscountSettings orderDiscount
    ) {
        double subtotal = 0.0;
        int totalQuantity = 0;

        for (CartItem item : items) {
            subtotal += item.getLineTotal();
            totalQuantity += item.getQuantity();
        }

        double discountAmount = 0.0;

        // Updated rule from your new POSPanel:
        // global discount applies only when total cart quantity is at least 5.
        if (totalQuantity >= GLOBAL_DISCOUNT_MINIMUM_QUANTITY && globalDiscount != null && globalDiscount.isEnabled()) {
            discountAmount = calculateDiscountAmount(subtotal, globalDiscount);
        }

        // Stock Manager order-level discount works independently.
        if (orderDiscount != null && orderDiscount.isEnabled()) {
            discountAmount = calculateDiscountAmount(subtotal, orderDiscount);
        }

        double finalTotal = Math.max(0.0, subtotal - discountAmount);
        return new CartTotals(subtotal, discountAmount, finalTotal, totalQuantity);
    }

    private double calculateDiscountAmount(double subtotal, DiscountSettings discount) {
        if (discount.getValue() <= 0) return 0.0;

        if (discount.isPercentage()) {
            return subtotal * (discount.getValue() / 100.0);
        }

        return subtotal >= discount.getValue() ? discount.getValue() : 0.0;
    }
}
