package org.example.application.usecase;


import org.example.application.port.PosGateway;
import org.example.domain.model.Item;

import java.util.List;
import java.util.Map;

public class StockManagementUseCase {
    private final PosGateway gateway;

    public StockManagementUseCase(PosGateway gateway) {
        this.gateway = gateway;
    }

    public String hireEmployee(String name, int contact, String password, String role) {
        return gateway.hireEmployee(name, contact, password, role);
    }

    public String addNewItem(String code, String name, String unit, String price) {
        return gateway.addNewItem(code, name, unit, price);
    }

    public String receiveStock(String code, String purchaseDate, String expiryDate, String quantity) {
        return gateway.receiveStock(code, purchaseDate, expiryDate, quantity);
    }

    public String restockShelf(String code, String quantity) {
        return gateway.restockShelf(code, quantity);
    }

    public String moveToOnlineInventory(String code, String quantity) {
        return gateway.moveToOnlineInventory(code, quantity);
    }

    public List<Item> getLowStockItems() {
        return gateway.getLowStockItems();
    }

    public Map<Item, Integer> getItemsToReshelve() {
        return gateway.getItemToReshelve();
    }

    public Map<Item, Integer> getItemsToOnline() {
        return gateway.getItemToOnline();
    }

}
