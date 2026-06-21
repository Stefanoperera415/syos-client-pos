package org.example.application.port;

import org.example.domain.model.CheckoutResult;
import org.example.domain.model.DiscountSettings;
import org.example.domain.model.Item;

import java.util.List;
import java.util.Map;

public interface PosGateway {
    boolean connect();
    void disconnect();



    String login(String username, String password, String role);

    Item getItem(String itemCode);

    DiscountSettings getGlobalDiscount();
    void setGlobalDiscount(DiscountSettings discount);

    CheckoutResult processSale(String cartPayload, double cashTendered, DiscountSettings orderDiscount);

    String hireEmployee(String name, int contact, String password, String role);
    String addNewItem(String code, String name, String unit, String price);
    String  receiveStock(String code, String purchaseDate, String expiryDate, String quantity);
    String restockShelf(String code, String quantity);
    String moveToOnlineInventory(String code, String quantity);

    String generateReports();

    List<Item> getLowStockItems();
    Map<Item,Integer> getItemToReshelve();
    Map<Item,Integer> getItemToOnline();


}
