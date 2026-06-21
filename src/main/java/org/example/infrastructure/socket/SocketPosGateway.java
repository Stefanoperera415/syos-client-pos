package org.example.infrastructure.socket;

import org.example.application.port.PosGateway;
import org.example.domain.model.CheckoutResult;
import org.example.domain.model.DiscountSettings;
import org.example.domain.model.Item;
import org.example.presentation.swing.POSPanel;
import org.example.presentation.swing.StockManagerPanel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class SocketPosGateway implements PosGateway {
    private final ClientSocketHandler socketHandler;
    private POSPanel posPanel;
    private StockManagerPanel stockManagerPanel;

    public SocketPosGateway(ClientSocketHandler socketHandler) {
        this.socketHandler = socketHandler;
    }

    public void setPosPanel(POSPanel panel) {
        this.posPanel = panel;
    }
    public void setStockManagerPanel(StockManagerPanel panel) {
        this.stockManagerPanel = panel;
    } //setters are used to connect the GUI panels after the gateway is created.



    public String sendCommand(String command) {
        return socketHandler.sendCommand(command);
    }

    @Override
    public boolean connect() {
        boolean connected = socketHandler.connect();
        if (connected) {
            socketHandler.setBroadcastListener(message -> {
                System.out.println("LIVE BROADCAST RECEIVED: " + message);

                if (message.startsWith("GLOBAL_DISCOUNT_UPDATED") && posPanel != null) {
                    posPanel.onGlobalDiscountUpdated();
                } else if (message.startsWith("STOCK_UPDATED") && stockManagerPanel != null) {
                    stockManagerPanel.onStockUpdated();
                }
            });
        }
        return connected;
    }

    @Override
    public void disconnect() {
        socketHandler.disconnect();
    }



    // All other methods remain exactly the same
    @Override
    public String login(String username, String password, String role) {
        return socketHandler.sendCommand("LOGIN|" + username + "|" + password + "|" + role);
    }

    @Override
    public Item getItem(String itemCode) {
        String response = socketHandler.sendCommand("GET_ITEM|" + itemCode);
        if (response == null || !response.startsWith("ITEM|")) return null;
        String[] data = response.split("\\|");
        if (data.length < 3) return null;
        return new Item(itemCode, data[1], Double.parseDouble(data[2]));
    }

    @Override
    public DiscountSettings getGlobalDiscount() {
        String response = socketHandler.sendCommand("GET_GLOBAL_DISCOUNT");
        if (response == null || !response.startsWith("GLOBAL_DISCOUNT|")) {
            return DiscountSettings.none();
        }
        String[] parts = response.split("\\|");
        if (parts.length < 4) return DiscountSettings.none();
        double value = Double.parseDouble(parts[1]);
        boolean percentage = Boolean.parseBoolean(parts[2]);
        boolean enabled = Boolean.parseBoolean(parts[3]);
        return new DiscountSettings(value, percentage, enabled);
    }

    @Override
    public void setGlobalDiscount(DiscountSettings discount) {
        socketHandler.sendCommand("SET_GLOBAL_DISCOUNT|" +
                discount.getValue() + "|" +
                discount.isPercentage() + "|" +
                discount.isEnabled());
    }

    @Override
    public CheckoutResult processSale(String cartPayload, double cashTendered, DiscountSettings orderDiscount) {
        String discountParam = "0|false";
        if (orderDiscount != null && orderDiscount.isEnabled()) {
            discountParam = orderDiscount.getValue() + "|" + orderDiscount.isPercentage();
        }
        String response = socketHandler.sendCommand(
                "PROCESS_SALE|" + cartPayload + "|" + cashTendered + "|" + discountParam);
        if (response != null && response.startsWith("CHECKOUT_SUCCESS")) {
            String[] data = response.split("\\|");
            double serverFinalTotal = data.length > 1 ? Double.parseDouble(data[1]) : 0.0;
            return new CheckoutResult(true, serverFinalTotal, response);
        }
        return new CheckoutResult(false, 0.0, response);
    }

    @Override
    public String hireEmployee(String name, int contact, String password, String role) {
        return socketHandler.sendCommand("HIRE_EMPLOYEE|" + name + "|" + contact + "|" + password + "|" + role);
    }

    @Override
    public String addNewItem(String code, String name, String unit, String price) {
        return socketHandler.sendCommand("ADD_NEW_ITEM|" + code + "|" + name + "|" + unit + "|" + price);
    }

    @Override
    public String receiveStock(String code, String purchaseDate, String expiryDate, String quantity) {
        return socketHandler.sendCommand("RECEIVE_STOCK|" + code + "|" + purchaseDate + "|" + expiryDate + "|" + quantity);
    }

    @Override
    public String restockShelf(String code, String quantity) {
        return socketHandler.sendCommand("RESTOCK_SHELF|" + code.toUpperCase() + "|" + quantity);
    }

    @Override
    public String moveToOnlineInventory(String code, String quantity) {
        return socketHandler.sendCommand("MOVE_TO_ONLINE|" + code.toUpperCase() + "|" + quantity);
    }

    @Override
    public String generateReports() {
        return socketHandler.sendCommand("GENERATE_REPORTS");
    }

    @Override
    public List<Item> getLowStockItems() {
        String response = socketHandler.sendCommand("GET_LOW_STOCK|");
        List<Item> lowStock = new ArrayList<>();

        if (response == null || !response.startsWith("LO W_STOCK|")) {
            return lowStock;
        }

        String data = response.substring(10); // remove "LOW_STOCK|"
        if (data.equals("NONE")) {
            return lowStock;
        }

        String[] items = data.split(";");
        for (String itemStr : items) {
            if (itemStr.trim().isEmpty()) continue;
            String[] parts = itemStr.split(":", 2);
            if (parts.length >= 2) {
                String code = parts[0].trim();
                String name = parts[1].trim();
                // Client Item only needs code + name for alerts
                lowStock.add(new Item(code, name, 0.0));
            }
        }
        return lowStock;
    }

    @Override
    public Map<Item, Integer> getItemToReshelve() {
        String response = socketHandler.sendCommand("GET_RESHELVE_ITEMS|");
        Map<Item, Integer> map = new HashMap<>();

        if (response == null || !response.startsWith("RESHELVE|")) {
            return map;
        }

        String data = response.substring(9); // remove "RESHELVE|"
        if (data.equals("NONE")) {
            return map;
        }

        String[] items = data.split(";");
        for (String itemStr : items) {
            if (itemStr.trim().isEmpty()) continue;
            String[] parts = itemStr.split(":", 3);
            if (parts.length >= 3) {
                String code = parts[0].trim();
                String name = parts[1].trim();
                int qty = Integer.parseInt(parts[2].trim());

                Item item = new Item(code, name, 0.0);
                map.put(item, qty);
            }
        }
        return map;
    }





    @Override
    public Map<Item, Integer> getItemToOnline() {
        String response = socketHandler.sendCommand("GET_ITEM_TO_ONLINE|");
        Map<Item, Integer> map = new HashMap<>();

        if (response == null || !response.startsWith("ITEM_TO_ONLINE|")) {
            return map;
        }
        String data = response.substring(15);
        if (data.equals("NONE")) {
            return map;
        }

        String[] items = data.split(";");
        for (String itemStr : items) {
            if (itemStr.trim().isEmpty()) continue;
            String[] parts = itemStr.split(":", 3);
            if (parts.length >= 3) {
                String code = parts[0].trim();
                String name = parts[1].trim();
                int qty = Integer.parseInt(parts[2].trim());

                Item item = new Item(code, name, 0.0);
                map.put(item, qty);
            }

        }
        return map;
    }


}