package org.example.application.usecase;


import org.example.application.port.PosGateway;
import org.example.domain.model.*;
import org.example.domain.service.DiscountCalculator;

import java.util.List;
import java.util.stream.Collectors;

public class PosUseCase {
    private final PosGateway gateway;
    private final DiscountCalculator discountCalculator;

    public PosUseCase(PosGateway gateway, DiscountCalculator discountCalculator) {
        this.gateway = gateway;
        this.discountCalculator = discountCalculator;
    }

    public CartItem addItemToCart(String code, int quantity) {
        Item item = gateway.getItem(code);
        if (item == null) return null;
        return new CartItem(item.getCode(), item.getName(), quantity, item.getUnitPrice());
    }

    public DiscountSettings getGlobalDiscount() {
        return gateway.getGlobalDiscount();
    }

    public void setGlobalDiscount(double value, boolean percentage, boolean enabled) {
        gateway.setGlobalDiscount(new DiscountSettings(value, percentage, enabled));
    }

    public CartTotals calculateTotals(List<CartItem> cartItems, DiscountSettings globalDiscount, DiscountSettings orderDiscount) {
        return discountCalculator.calculate(cartItems, globalDiscount, orderDiscount);
    }

    public CheckoutResult checkout(List<CartItem> cartItems, double cashTendered, DiscountSettings orderDiscount) {
        String cartPayload = cartItems.stream()
                .map(item -> item.getItemCode() + ":" + item.getQuantity())
                .collect(Collectors.joining(","));

        return gateway.processSale(cartPayload, cashTendered, orderDiscount);
    }
}
