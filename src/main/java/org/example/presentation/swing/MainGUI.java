package org.example.presentation.swing;

import org.example.application.usecase.PosUseCase;
import org.example.application.usecase.ReportUseCase;
import org.example.application.usecase.StockManagementUseCase;
import org.example.infrastructure.socket.SocketPosGateway;
import org.example.presentation.swing.util.UiStyles;

import javax.swing.*;
import java.awt.*;

public class MainGUI extends JFrame {
    private final String role;
    private final String username;
    private final PosUseCase posUseCase;
    private final StockManagementUseCase stockManagementUseCase;
    private final ReportUseCase reportUseCase;
    private final SocketPosGateway gateway;          // ← NEW FIELD

    public MainGUI(
            String role,
            String username,
            PosUseCase posUseCase,
            StockManagementUseCase stockManagementUseCase,
            ReportUseCase reportUseCase,
            SocketPosGateway gateway
    ) {
        this.role = role;
        this.username = username;
        this.posUseCase = posUseCase;
        this.stockManagementUseCase = stockManagementUseCase;
        this.reportUseCase = reportUseCase;
        this.gateway = gateway;

        setTitle("SYOS – Synex Outlet Store | " + role + " · " + username);
        setSize(1350, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 650));
        getContentPane().setBackground(UiStyles.BG);

        initUI();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Create POSPanel first so we can reference it for live hooks
        POSPanel posPanel = new POSPanel(posUseCase, role);
        tabs.addTab("Point of Sale", posPanel);

        if ("Stock Manager".equals(role)) {
            StockManagerPanel stockPanel = new StockManagerPanel(stockManagementUseCase, reportUseCase, posUseCase);
            gateway.setStockManagerPanel(stockPanel);           // ← LIVE HOOK alert systems, discount changes , update of stocks
            tabs.addTab("Stock Management", stockPanel);
        } else if ("Cashier".equals(role)) {
            gateway.setPosPanel(posPanel);                      // ← LIVE HOOK (discount changes)
        }

        add(tabs, BorderLayout.CENTER);

        JLabel status = new JLabel("   Connected to Server | Role: " + role + " | User: " + username);
        status.setFont(UiStyles.SMALL);
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        add(status, BorderLayout.SOUTH);
    }
}