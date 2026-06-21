package org.example.presentation.swing;

import org.example.application.usecase.PosUseCase;
import org.example.application.usecase.ReportUseCase;
import org.example.application.usecase.StockManagementUseCase;
import org.example.domain.model.Item;
import org.example.presentation.swing.ui.RoundedBorder;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StockManagerPanel extends JPanel {
    private final StockManagementUseCase stockManagementUseCase;
    private final ReportUseCase reportUseCase;
    private final PosUseCase posUseCase;

    private JLabel liveStatusLabel;
    private Timer statusResetTimer;

    // ── Design tokens copied from your provided StockManagerPanel style ──
    private static final Color BG           = new Color(0xF7F8FC);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color BORDER_CLR   = new Color(0xE8EAF0);

    private static final Color BLUE         = new Color(0x2563EB);
    private static final Color BLUE_LIGHT   = new Color(0xEFF6FF);
    private static final Color GREEN        = new Color(0x16A34A);
    private static final Color GREEN_LIGHT  = new Color(0xF0FDF4);
    private static final Color AMBER        = new Color(0xD97706);
    private static final Color AMBER_LIGHT  = new Color(0xFFFBEB);
    private static final Color TEAL         = new Color(0x0D9488);
    private static final Color TEAL_LIGHT   = new Color(0xF0FDFA);
    private static final Color SLATE        = new Color(0x475569);
    private static final Color SLATE_LIGHT  = new Color(0xF1F5F9);
    private static final Color PURPLE       = new Color(0x7C3AED);
    private static final Color PURPLE_LIGHT = new Color(0xF5F3FF);

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,   15);
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN,  13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN,  11);
    private static final Font FONT_MONO   = new Font("Consolas", Font.PLAIN,  12);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN,  12);

    public StockManagerPanel(StockManagementUseCase stockManagementUseCase,
                             ReportUseCase reportUseCase,
                             PosUseCase posUseCase) {
        this.stockManagementUseCase = stockManagementUseCase;
        this.reportUseCase = reportUseCase;
        this.posUseCase = posUseCase;

        setLayout(new GridBagLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        initUI();
        refreshStockAlerts();
    }

    private void initUI() {
        removeAll();
        setLayout(new BorderLayout(0, 22));

        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);

        JLabel pageTitle = new JLabel("Stock Manager Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        pageTitle.setForeground(new Color(0x0F172A));

        JLabel subtitle = new JLabel("Manage employees, items, inventory movements, discounts and reports from one clean workspace.");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(new Color(0x64748B));
        subtitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        titleBlock.add(pageTitle);
        titleBlock.add(subtitle);

        liveStatusLabel = new JLabel("🟢 Connected • Live updates enabled");
        liveStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        liveStatusLabel.setForeground(GREEN.darker());
        liveStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        liveStatusLabel.setOpaque(true);
        liveStatusLabel.setBackground(GREEN_LIGHT);
        liveStatusLabel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xBBF7D0), 1, 18),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        header.add(titleBlock, BorderLayout.CENTER);
        header.add(liveStatusLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        Object[][] cards = {
                {"👤", "Hire New Employee",        "Add a cashier or stock manager",           BLUE,   BLUE_LIGHT},
                {"＋", "Add New Item",             "Register a new product in the system",     BLUE,   BLUE_LIGHT},
                {"📦", "Receive New Stock",        "Record incoming stock from supplier",      GREEN,  GREEN_LIGHT},
                {"💰", "Set Global Discount",      "Configure discount rules clearly",         PURPLE, PURPLE_LIGHT},
                {"📤", "Restock Shelf",            "Move items from storage to shelf",         AMBER,  AMBER_LIGHT},
                {"🌐", "Move to Online Inventory", "Move items from storage to online",        TEAL,   TEAL_LIGHT},
                {"📊", "Generate Reports",         "View stock, sales and inventory reports",  SLATE,  SLATE_LIGHT},
        };

        Runnable[] actions = {
                this::hireEmployee,
                this::addNewItem,
                this::receiveNewStock,
                this::setGlobalDiscount,
                this::restockShelf,
                this::moveToOnlineInventory,
                this::generateReports
        };

        JPanel cardsGrid = new JPanel(new GridLayout(0, 2, 18, 18));
        cardsGrid.setOpaque(false);

        for (int i = 0; i < cards.length; i++) {
            final int index = i;
            JPanel card = buildCard(
                    (String) cards[i][0],
                    (String) cards[i][1],
                    (String) cards[i][2],
                    (Color) cards[i][3],
                    (Color) cards[i][4]
            );

            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { actions[index].run(); }
                @Override public void mouseEntered(MouseEvent e) {
                    card.setBackground((Color) cards[index][4]);
                    card.repaint();
                }
                @Override public void mouseExited(MouseEvent e) {
                    card.setBackground(CARD_BG);
                    card.repaint();
                }
            });

            cardsGrid.add(card);
        }

        JPanel quickHelp = new JPanel(new BorderLayout(12, 0));
        quickHelp.setBackground(new Color(0xEEF2FF));
        quickHelp.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xC7D2FE), 1, 14),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        JLabel helpIcon = new JLabel("💡");
        helpIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel helpText = new JLabel("Tip: use the cards below for your service");
        helpText.setFont(FONT_BODY);
        helpText.setForeground(new Color(0x4338CA));
        quickHelp.add(helpIcon, BorderLayout.WEST);
        quickHelp.add(helpText, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(quickHelp, BorderLayout.NORTH);
        content.add(cardsGrid, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void onStockUpdated() {
        SwingUtilities.invokeLater(() -> {
            liveStatusLabel.setText("● Live stock update received • " +
                    new SimpleDateFormat("HH:mm:ss").format(new Date()));
            liveStatusLabel.setForeground(GREEN.darker());
            liveStatusLabel.setBackground(GREEN_LIGHT);

            // Reset timer
            if (statusResetTimer != null && statusResetTimer.isRunning()) {
                statusResetTimer.stop();
            }
            statusResetTimer = new Timer(6000, e ->
                    liveStatusLabel.setText("● Connected • Live updates enabled"));
            statusResetTimer.setRepeats(false);
            statusResetTimer.start();

            //
            refreshStockAlerts();
        });
    }

    private void refreshStockAlerts() {
        try {
            // Add small delay to ensure server data is ready after login
            SwingUtilities.invokeLater(() -> {
                try {
                    List<Item> lowStockItems = stockManagementUseCase.getLowStockItems();
                    Map<Item, Integer> itemsToReshelve = stockManagementUseCase.getItemsToReshelve();
                    Map<Item, Integer> itemsToOnline = stockManagementUseCase.getItemsToOnline();

                    StringBuilder message = new StringBuilder("🔔 SYOS STOCK ALERTS\n\n");

                    boolean hasAlerts = false;

                    if (!lowStockItems.isEmpty()) {
                        hasAlerts = true;
                        message.append("● LOW STOCK IN STORAGE (Need Reorder):\n");
                        for (Item item : lowStockItems) {
                            message.append("   • ").append(item.getName())
                                    .append(" (").append(item.getCode()).append(")\n");
                        }
                        message.append("\n");
                    }

                    if (!itemsToReshelve.isEmpty()) {
                        hasAlerts = true;
                        message.append("📦 ITEMS NEEDING RESHELVING:\n");
                        for (var entry : itemsToReshelve.entrySet()) {
                            message.append("   • ").append(entry.getKey().getName())
                                    .append(" — Recommend moving ").append(entry.getValue()).append(" units\n");
                        }
                        message.append("\n");
                    }

                    if (!itemsToOnline.isEmpty()) {
                        hasAlerts = true;
                        message.append("🌐 ITEMS NEEDING ONLINE INVENTORY:\n");
                        for (var entry : itemsToOnline.entrySet()) {
                            message.append("   • ").append(entry.getKey().getName())
                                    .append(" — Recommend moving ").append(entry.getValue()).append(" units\n");
                        }
                    }

                    if (hasAlerts) {
                        Toolkit.getDefaultToolkit().beep();
                        JOptionPane.showMessageDialog(this,
                                message.toString(),
                                "SYOS Stock Manager - Urgent Alerts",
                                JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,"SYOS Stock Manager - All good!");
                    }
                } catch (Exception ex) {
                    System.err.println("Alert refresh failed: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Alert system error: " + e.getMessage());
        }
    }


    private JPanel buildCard(String icon, String title, String desc, Color accent, Color hoverBg) {
        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 16),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(350, 94));

        JPanel iconBubble = new JPanel(new BorderLayout());
        iconBubble.setPreferredSize(new Dimension(50, 50));
        iconBubble.setBackground(hoverBg);
        iconBubble.setBorder(new RoundedBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45), 1, 16));
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 23));
        iconBubble.add(iconLabel, BorderLayout.CENTER);
        card.add(iconBubble, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(0x0F172A));

        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(FONT_SMALL);
        descLabel.setForeground(new Color(0x64748B));
        descLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        text.add(titleLabel);
        text.add(descLabel);
        card.add(text, BorderLayout.CENTER);

        JLabel arrow = new JLabel("Open  ›");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 12));
        arrow.setForeground(accent);
        card.add(arrow, BorderLayout.EAST);

        return card;
    }

    private void hireEmployee() {
        FormResult result = showFormDialog(
                "Hire New Employee",
                "Create login details for a cashier or stock manager.",
                BLUE,
                new FieldSpec("name", "Employee Name", "e.g. John Perera", false, null),
                new FieldSpec("contact", "Contact Number", "Digits only", false, null),
                new FieldSpec("password", "Password", "Temporary password", true, null),
                new FieldSpec("role", "Role", null, false, new String[]{"Cashier", "Stock Manager"})
        );
        if (result == null) return;

        try {
            int contact = Integer.parseInt(result.get("contact"));
            String response = stockManagementUseCase.hireEmployee(
                    result.get("name"),
                    contact,
                    result.get("password"),
                    result.get("role")
            );
            showSuccess("Employee hired successfully!", response);
        } catch (NumberFormatException exception) {
            showError("Invalid contact number.", "Please enter digits only, without spaces or letters.");
        }
    }

    private void addNewItem() {
        FormResult result = showFormDialog(
                "Add New Item",
                "Register a new product before receiving stock.",
                BLUE,
                new FieldSpec("code", "Item Code", "e.g. ITM001", false, null),
                new FieldSpec("name", "Item Name", "e.g. Milk Powder", false, null),
                new FieldSpec("unit", "Unit", "e.g. 1L, Packet, kg", false, null),
                new FieldSpec("price", "Price (Rs.)", "e.g. 450.00", false, null)
        );
        if (result == null) return;

        String response = stockManagementUseCase.addNewItem(
                result.get("code"),
                result.get("name"),
                result.get("unit"),
                result.get("price")
        );
        showSuccess("Item added to system!", response);
    }

    private void receiveNewStock() {
        FormResult result = showFormDialog(
                "Receive New Stock",
                "Record supplier stock into storage inventory.",
                GREEN,
                new FieldSpec("code", "Item Code", "e.g. ITM001", false, null),
                new FieldSpec("purchaseDate", "Purchase Date", "yyyy-mm-dd", false, null),
                new FieldSpec("expiryDate", "Expiry Date", "yyyy-mm-dd", false, null),
                new FieldSpec("quantity", "Quantity", "e.g. 50", false, null)
        );
        if (result == null) return;

        String response = stockManagementUseCase.receiveStock(
                result.get("code"),
                result.get("purchaseDate"),
                result.get("expiryDate"),
                result.get("quantity")
        );
        showSuccess("Stock received and recorded!", response);
    }

    private void restockShelf() {
        FormResult result = showFormDialog(
                "Restock Shelf",
                "Move quantity from storage inventory to shelf inventory.",
                AMBER,
                new FieldSpec("code", "Item Code", "e.g. ITM001", false, null),
                new FieldSpec("quantity", "Quantity to Move", "e.g. 20", false, null)
        );
        if (result == null) return;

        String response = stockManagementUseCase.restockShelf(result.get("code"), result.get("quantity"));

        if ("SHELF_RESTOCKED".equals(response)) {
            showSuccess("Shelf restocked successfully!", null);
        } else {
            showError("Failed to restock shelf", cleanError(response));
        }
    }

    private void moveToOnlineInventory() {
        FormResult result = showFormDialog(
                "Move to Online Inventory",
                "Move quantity from storage inventory to online inventory.",
                TEAL,
                new FieldSpec("code", "Item Code", "e.g. ITM001", false, null),
                new FieldSpec("quantity", "Quantity to Move", "e.g. 15", false, null)
        );
        if (result == null) return;

        String response = stockManagementUseCase.moveToOnlineInventory(result.get("code"), result.get("quantity"));

        if ("ONLINE_RESTOCKED".equals(response)) {
            showSuccess("Online inventory updated!", null);
        } else {
            showError("Failed to move to online inventory", cleanError(response));
        }
    }

    private void generateReports() {
        JDialog progress = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Loading Reports", true);
        progress.setSize(360, 110);
        progress.setLocationRelativeTo(this);
        progress.setLayout(new BorderLayout(0, 0));
        progress.setUndecorated(true);

        JPanel progressPanel = new JPanel(new BorderLayout(12, 12));
        progressPanel.setBackground(CARD_BG);
        progressPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 14),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));
        JLabel progressLabel = new JLabel("Compiling your reports…");
        progressLabel.setFont(FONT_BODY);
        progressLabel.setForeground(SLATE);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(300, 5));
        bar.setBorderPainted(false);
        bar.setBackground(BORDER_CLR);
        bar.setForeground(PURPLE);
        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(bar, BorderLayout.SOUTH);
        progress.add(progressPanel);
        progress.getRootPane().setBorder(BorderFactory.createLineBorder(BORDER_CLR));

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return reportUseCase.generateReports();
            }

            @Override protected void done() {
                progress.dispose();
                try {
                    String report = get();
                    if (report == null || report.isBlank()) {
                        showError("Could not generate reports.", "Server did not return a valid report.");
                        return;
                    }
                    showReportDashboard(report);
                } catch (Exception exception) {
                    showError("Error generating reports.", exception.getMessage());
                }
            }
        };
        worker.execute();
        progress.setVisible(true);
    }

    // ── Report dashboard UI copied from your provided file, adapted to raw report text ──
    private static class Section {
        String id;
        String title;
        String emoji;
        List<String> lines = new ArrayList<>();
    }

    private List<Section> parseReport(String raw) {
        List<Section> sections = new ArrayList<>();
        Section current = null;

        String[][] sectionMeta = {
                {"§1", "Bill Report",       "🧾"},
                {"§2", "Stock Report",      "📦"},
                {"§3", "Reorder Report",    "🔁"},
                {"§4", "Reshelving Report", "📤"},
                {"§5", "Daily Sale Report", "📊"},
        };

        for (String line : raw.split("\\n")) {
            String trimmed = line.trim();
            String matchedTitle = null;
            String matchedEmoji = null;
            String matchedId = null;

            for (String[] meta : sectionMeta) {
                if (trimmed.contains(meta[0])) {
                    matchedId = meta[0];
                    matchedTitle = meta[1];
                    matchedEmoji = meta[2];
                    break;
                }
            }

            if (matchedTitle != null) {
                if (current != null) sections.add(current);
                current = new Section();
                current.id = matchedId;
                current.title = matchedTitle;
                current.emoji = matchedEmoji;
                continue;
            }

            if (trimmed.startsWith("═") || trimmed.startsWith("─") || trimmed.startsWith("·")
                    || trimmed.startsWith("Generating report") || trimmed.startsWith("Report generation")
                    || trimmed.startsWith("=== ") || trimmed.isEmpty() && current == null) {
                continue;
            }

            if (current != null && !trimmed.isEmpty()) current.lines.add(trimmed);
        }
        if (current != null) sections.add(current);
        return sections;
    }

    private void showReportDashboard(String raw) {
        List<Section> sections = parseReport(raw);
        if (sections.isEmpty()) {
            showRawReport(raw);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "SYOS Reports Dashboard", true);
        dialog.setSize(980, 720);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x1E293B));
        header.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));
        JLabel headerTitle = new JLabel("📊  SYOS Reports Dashboard");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerTitle.setForeground(Color.WHITE);
        JLabel headerDate = new JLabel(new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date()));
        headerDate.setFont(FONT_SMALL);
        headerDate.setForeground(new Color(0x94A3B8));
        header.add(headerTitle, BorderLayout.WEST);
        header.add(headerDate, BorderLayout.EAST);
        dialog.add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(0xF8FAFC));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_CLR));
        sidebar.setPreferredSize(new Dimension(200, 0));

        JPanel contentArea = new JPanel();
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));
        contentArea.setBackground(BG);
        contentArea.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(null);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);
        contentScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        contentScroll.getHorizontalScrollBar().setUnitIncrement(16);

        Color[] accentColors = {BLUE, GREEN, AMBER, TEAL, PURPLE, SLATE};
        Color[] lightColors = {BLUE_LIGHT, GREEN_LIGHT, AMBER_LIGHT, TEAL_LIGHT, PURPLE_LIGHT, SLATE_LIGHT};

        for (int i = 0; i < sections.size(); i++) {
            Section section = sections.get(i);
            Color accent = accentColors[Math.min(i, accentColors.length - 1)];
            Color light = lightColors[Math.min(i, lightColors.length - 1)];

            JPanel tab = buildSidebarTab(section.emoji + "  " + section.title, accent);
            final int index = i;
            tab.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    Component target = contentArea.getComponent(index * 2);
                    Rectangle bounds = target.getBounds();
                    contentScroll.getViewport().scrollRectToVisible(new Rectangle(0, bounds.y, 1, bounds.height));
                }
            });
            sidebar.add(tab);
            sidebar.add(Box.createVerticalStrut(2));

            JPanel card = buildSectionCard(section, accent, light);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentArea.add(card);
            contentArea.add(Box.createVerticalStrut(16));
        }
        sidebar.add(Box.createVerticalGlue());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, contentScroll);
        split.setDividerSize(0);
        split.setBorder(null);
        dialog.add(split, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        footer.setBackground(new Color(0xF8FAFC));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));
        JButton closeButton = new JButton("Close");
        closeButton.setFont(FONT_BODY);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(SLATE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(9, 24, 9, 24));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> dialog.dispose());
        footer.add(closeButton);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel buildSidebarTab(String label, Color accent) {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(new Color(0xF8FAFC));
        tab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60)),
                BorderFactory.createEmptyBorder(11, 16, 11, 12)
        ));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(FONT_SMALL);
        labelComponent.setForeground(new Color(0x475569));
        tab.add(labelComponent, BorderLayout.CENTER);
        tab.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                tab.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
                tab.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                tab.setBackground(new Color(0xF8FAFC));
                tab.repaint();
            }
        });
        return tab;
    }

    private JPanel buildSectionCard(Section section, Color accent, Color light) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 12),
                BorderFactory.createEmptyBorder(0, 0, 16, 0)
        ));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(light);
        cardHeader.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        JLabel cardTitle = new JLabel(section.emoji + "  " + section.title);
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cardTitle.setForeground(accent.darker());
        cardHeader.add(cardTitle, BorderLayout.WEST);
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 18, 0, 18));

        switch (section.id) {
            case "§1" -> body.add(buildBillsPanel(section.lines, accent));
            case "§2" -> body.add(buildStockPanel(section.lines, accent));
            case "§3" -> body.add(buildReorderPanel(section.lines, accent));   // ← FIXED
            case "§5" -> body.add(buildDailySalePanel(section.lines, accent));
            default -> body.add(buildGenericPanel(section.lines, accent));
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildReorderPanel(List<String> lines, Color accent) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);

        boolean hasLowStock = false;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.contains("below reorder level") || trimmed.contains("sufficient")) {
                JLabel header = new JLabel(trimmed);
                header.setFont(FONT_TITLE);
                header.setForeground(accent);
                wrapper.add(header);
                wrapper.add(Box.createVerticalStrut(12));
                continue;
            }

            if (trimmed.startsWith("- ") || trimmed.startsWith("  - ")) {
                hasLowStock = true;
                JLabel itemLabel = new JLabel("   • " + trimmed);
                itemLabel.setFont(FONT_BODY);
                itemLabel.setForeground(new Color(0xDC2626)); // red for low stock
                wrapper.add(itemLabel);
                wrapper.add(Box.createVerticalStrut(4));
            }
        }

        if (!hasLowStock) {
            JLabel emptyMsg = new JLabel("✅ All stock levels are sufficient — no items need reordering.");
            emptyMsg.setFont(FONT_BODY);
            emptyMsg.setForeground(new Color(0x16A34A));
            wrapper.add(emptyMsg);
        }

        return wrapper;
    }

    private JComponent buildBillsPanel(List<String> lines, Color accent) {
        List<Object[]> rows = new ArrayList<>();
        double grandTotal = 0;
        for (String line : lines) {
            if (line.startsWith("#") || line.startsWith("TOTAL")) {
                String[] parts = line.trim().split("\\s{2,}");
                if (parts.length >= 3 && !line.startsWith("TOTAL")) {
                    rows.add(new Object[]{parts[0], parts[1], parts.length > 2 ? parts[2] : "", parts.length > 3 ? parts[3] : ""});
                    try { grandTotal += Double.parseDouble(parts[2].replace(",", "")); } catch (Exception ignored) {}
                }
            }
        }

        String[] columns = {"Bill #", "Type", "Total (Rs.)", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Object[] row : rows) model.addRow(row);

        JTable table = styledTable(model, accent);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(80);
        columnModel.getColumn(1).setPreferredWidth(120);
        columnModel.getColumn(2).setPreferredWidth(130);
        columnModel.getColumn(3).setPreferredWidth(150);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(right);

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.add(buildStatPill("Total Revenue", "Rs. " + String.format("%,.2f", grandTotal), accent), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new RoundedBorder(BORDER_CLR, 1, 8));
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildStockPanel(List<String> lines, Color accent) {
        List<Object[]> rows = new ArrayList<>();
        int totalUnits = 0;
        for (String line : lines) {
            if (line.startsWith("BATCH-") || line.startsWith("TOTAL")) {
                String[] parts = line.trim().split("\\s{2,}");
                if (parts.length >= 3 && !line.startsWith("TOTAL")) {
                    rows.add(new Object[]{parts[0], parts[1], parts[2]});
                    try { totalUnits += Integer.parseInt(parts[2].replace(",", "").trim()); } catch (Exception ignored) {}
                }
            }
        }

        String[] columns = {"Batch ID", "Expiry Date", "Qty"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Object[] row : rows) model.addRow(row);

        JTable table = styledTable(model, accent);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(200);
        columnModel.getColumn(1).setPreferredWidth(120);
        columnModel.getColumn(2).setPreferredWidth(80);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(right);

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.add(buildStatPill("Total Units in Storage", String.format("%,d", totalUnits), accent), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new RoundedBorder(BORDER_CLR, 1, 8));
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildDailySalePanel(List<String> lines, Color accent) {
        Map<String, String> stats = new LinkedHashMap<>();
        for (String line : lines) {
            if (line.contains(":")) {
                int index = line.indexOf(':');
                stats.put(line.substring(0, index).trim(), line.substring(index + 1).trim());
            }
        }

        JPanel grid = new JPanel(new GridLayout(1, Math.max(1, stats.size()), 12, 0));
        grid.setOpaque(false);
        Color[] lights = {BLUE_LIGHT, GREEN_LIGHT, TEAL_LIGHT, PURPLE_LIGHT};
        int colorIndex = 0;
        for (Map.Entry<String, String> entry : stats.entrySet()) {
            grid.add(buildBigStatCard(entry.getKey(), entry.getValue(), accent, lights[Math.min(colorIndex, lights.length - 1)]));
            colorIndex++;
        }
        if (stats.isEmpty()) grid.add(buildGenericPanel(lines, accent));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(grid, BorderLayout.NORTH);
        return wrapper;
    }

    private JComponent buildGenericPanel(List<String> lines, Color accent) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        for (String line : lines) {
            if (line.startsWith("┌") || line.startsWith("│") || line.startsWith("└") || line.startsWith("├")) {
                JLabel label = new JLabel(line);
                label.setFont(FONT_MONO);
                label.setForeground(new Color(0x334155));
                label.setBorder(BorderFactory.createEmptyBorder(1, 4, 1, 0));
                wrapper.add(label);
            } else if (line.startsWith("✅")) {
                wrapper.add(buildRowPill(line, accent));
            } else if (line.startsWith("ⓘ") || line.startsWith("ℹ")) {
                JPanel info = new JPanel(new BorderLayout());
                info.setBackground(BLUE_LIGHT);
                info.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(BLUE, 1, 8),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
                JLabel label = new JLabel(line);
                label.setFont(FONT_BODY);
                label.setForeground(BLUE.darker());
                info.add(label);
                info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                wrapper.add(info);
            } else {
                JLabel label = new JLabel(line);
                label.setFont(FONT_BODY);
                label.setForeground(new Color(0x475569));
                label.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 0));
                wrapper.add(label);
            }
            wrapper.add(Box.createVerticalStrut(2));
        }
        return wrapper;
    }

    private JPanel buildStatPill(String label, String value, Color accent) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pill.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
        pill.setBorder(new RoundedBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60), 1, 20));
        JLabel labelComponent = new JLabel(label + ":  " + value);
        labelComponent.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelComponent.setForeground(accent.darker());
        pill.add(labelComponent);
        panel.add(pill);
        return panel;
    }

    private JPanel buildBigStatCard(String label, String value, Color accent, Color light) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(light);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80), 1, 10),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent.darker());
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(FONT_SMALL);
        labelComponent.setForeground(new Color(0x64748B));
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelComponent, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildRowPill(String text, Color accent) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 8));
        row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 3, 0, 0, accent),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(new Color(0x334155));
        row.add(label);
        return row;
    }

    private JTable styledTable(DefaultTableModel model, Color accent) {
        JTable table = new JTable(model);
        table.setFont(FONT_SMALL);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_CLR);
        table.setSelectionBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
        table.setSelectionForeground(new Color(0x1E293B));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(CARD_BG);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(selected
                        ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30)
                        : (row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC)));
                setForeground(new Color(0x334155));
                return this;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
        header.setForeground(accent.darker());
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        header.setReorderingAllowed(false);
        return table;
    }

    private void showRawReport(String raw) {
        JTextArea area = new JTextArea(raw);
        area.setFont(FONT_MONO);
        area.setEditable(false);
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "SYOS Reports", true);
        dialog.setSize(900, 650);
        dialog.setLocationRelativeTo(this);
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        JButton close = new JButton("Close");
        close.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(close);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void setGlobalDiscount() {
        JDialog dialog = createBaseDialog("Set Global Discount", 500, 380);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel title = new JLabel("💰 Global Discount Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(PURPLE.darker());
        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel description = new JLabel("<html><span style='color:#64748b'>This discount is applied by the POS when the order qualifies.</span></html>");
        description.setFont(FONT_BODY);
        gbc.gridy = 1;
        panel.add(description, gbc);

        JCheckBox enabledBox = new JCheckBox("Enable global discount");
        enabledBox.setFont(new Font("Segoe UI", Font.BOLD, 13));
        enabledBox.setSelected(true);
        enabledBox.setOpaque(false);
        gbc.gridy = 2;
        panel.add(enabledBox, gbc);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(8, 0, 8, 0);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.weightx = 1.0;

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Percentage (%)", "Fixed Rs."});
        styleCombo(typeCombo);
        JTextField valueField = createStyledField("e.g. 10");
        valueField.setText("10");

        fgbc.gridx = 0; fgbc.gridy = 0;
        form.add(label("Discount Type"), fgbc);
        fgbc.gridy = 1;
        form.add(typeCombo, fgbc);
        fgbc.gridy = 2;
        form.add(label("Discount Value"), fgbc);
        fgbc.gridy = 3;
        form.add(valueField, fgbc);

        gbc.gridy = 3;
        panel.add(form, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton cancelButton = secondaryButton("Cancel");
        JButton saveButton = primaryButton("Save Discount", PURPLE);
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(18, 0, 0, 0);
        panel.add(buttonPanel, gbc);

        cancelButton.addActionListener(e -> dialog.dispose());
        saveButton.addActionListener(e -> {
            try {
                double value = Double.parseDouble(valueField.getText().trim());
                if (value <= 0) throw new NumberFormatException();

                boolean isPercentage = ((String) typeCombo.getSelectedItem()).contains("Percentage");
                boolean enabled = enabledBox.isSelected();

                if (isPercentage && value > 100) {
                    showError("Invalid percentage", "Percentage discount cannot be more than 100%.");
                    return;
                }

                posUseCase.setGlobalDiscount(value, isPercentage, enabled);

                showSuccess("Global discount updated successfully!",
                        enabled ? "Enabled: " + value + (isPercentage ? "%" : " Rs.") : "Disabled");

                dialog.dispose();
            } catch (Exception ex) {
                showError("Invalid value", "Please enter a positive number.");
            }
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private static class FieldSpec {
        final String key;
        final String label;
        final String placeholder;
        final boolean password;
        final String[] options;

        FieldSpec(String key, String label, String placeholder, boolean password, String[] options) {
            this.key = key;
            this.label = label;
            this.placeholder = placeholder;
            this.password = password;
            this.options = options;
        }
    }

    private static class FormResult {
        private final Map<String, String> values = new LinkedHashMap<>();
        String get(String key) { return values.getOrDefault(key, "").trim(); }
    }

    private FormResult showFormDialog(String title, String description, Color accent, FieldSpec... fields) {
        JDialog dialog = createBaseDialog(title, 520, Math.max(320, 190 + fields.length * 76));

        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(accent.darker());
        JLabel descLabel = new JLabel("<html><span style='color:#64748b'>" + escapeHtml(description) + "</span></html>");
        descLabel.setFont(FONT_BODY);
        descLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        header.add(titleLabel);
        header.add(descLabel);
        panel.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        Map<String, JComponent> inputs = new LinkedHashMap<>();
        for (int i = 0; i < fields.length; i++) {
            FieldSpec field = fields[i];
            gbc.gridy = i * 2;
            form.add(label(field.label), gbc);

            JComponent input;
            if (field.options != null) {
                JComboBox<String> combo = new JComboBox<>(field.options);
                styleCombo(combo);
                input = combo;
            } else if (field.password) {
                JPasswordField passwordField = new JPasswordField();
                styleTextField(passwordField, field.placeholder);
                input = passwordField;
            } else {
                input = createStyledField(field.placeholder);
            }
            gbc.gridy = i * 2 + 1;
            form.add(input, gbc);
            inputs.put(field.key, input);
        }
        panel.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel validationLabel = new JLabel(" ");
        validationLabel.setFont(FONT_SMALL);
        validationLabel.setForeground(new Color(0xDC2626));
        footer.add(validationLabel, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancelButton = secondaryButton("Cancel");
        JButton saveButton = primaryButton("Save", accent);
        buttons.add(cancelButton);
        buttons.add(saveButton);
        footer.add(buttons, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);

        final FormResult[] result = new FormResult[1];

        cancelButton.addActionListener(e -> dialog.dispose());
        saveButton.addActionListener(e -> {
            FormResult formResult = new FormResult();
            for (FieldSpec field : fields) {
                String value = readInputValue(inputs.get(field.key));
                if (isBlank(value)) {
                    validationLabel.setText("Please fill: " + field.label);
                    return;
                }
                formResult.values.put(field.key, value.trim());
            }
            result[0] = formResult;
            dialog.dispose();
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
        return result[0];
    }

    private JDialog createBaseDialog(String title, int width, int height) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(width, height);
        dialog.setMinimumSize(new Dimension(Math.min(width, 420), Math.min(height, 300)));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        return dialog;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(0x334155));
        return label;
    }

    private JTextField createStyledField(String placeholder) {
        JTextField field = new JTextField();
        styleTextField(field, placeholder);
        return field;
    }

    private void styleTextField(JTextField field, String placeholder) {
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 10),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setToolTipText(placeholder == null ? "" : placeholder);
        field.setPreferredSize(new Dimension(320, 42));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(320, 42));
        combo.setBorder(new RoundedBorder(BORDER_CLR, 1, 10));
    }

    private JButton primaryButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY);
        button.setForeground(SLATE);
        button.setBackground(new Color(0xF8FAFC));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 10),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)
        ));
        return button;
    }

    private String readInputValue(JComponent input) {
        if (input instanceof JPasswordField passwordField) {
            return new String(passwordField.getPassword());
        }
        if (input instanceof JTextField textField) {
            return textField.getText();
        }
        if (input instanceof JComboBox<?> comboBox) {
            Object selected = comboBox.getSelectedItem();
            return selected == null ? "" : selected.toString();
        }
        return "";
    }

    private String cleanError(String response) {
        return response == null ? "Unknown error" : response.replace("ERROR|", "").trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showSuccess(String message, String detail) {
        String body = detail != null && !detail.isEmpty()
                ? "<br><small style='color:#64748b'>" + escapeHtml(detail) + "</small>"
                : "";
        JOptionPane.showMessageDialog(this,
                "<html><b>" + escapeHtml(message) + "</b>" + body + "</html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message, String detail) {
        String body = detail != null && !detail.isEmpty()
                ? "<br><small>" + escapeHtml(detail) + "</small>"
                : "";
        JOptionPane.showMessageDialog(this,
                "<html><b>" + escapeHtml(message) + "</b>" + body + "</html>",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void showStockAlerts() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Get data from use case (already available)
                List<Item> lowStockItems = stockManagementUseCase.getLowStockItems();  // you already have this in StockService
                Map<Item, Integer> itemsToReshelve = stockManagementUseCase.getItemsToReshelve();

                StringBuilder message = new StringBuilder("🔔 STOCK ALERTS\n\n");

                if (!lowStockItems.isEmpty()) {
                    message.append("LOW STOCK IN STORAGE (Reorder needed):\n");
                    for (Item item : lowStockItems) {
                        message.append("• ").append(item.getName()).append("\n");
                    }
                    message.append("\n");
                }

                if (!itemsToReshelve.isEmpty()) {
                    message.append("ITEMS NEEDING RESHELVING:\n");
                    for (var entry : itemsToReshelve.entrySet()) {
                        message.append("• ").append(entry.getKey().getName())
                                .append(" — ").append(entry.getValue()).append(" units recommended\n");
                    }
                }

                if (message.length() > 30) {   // only show if there is something to alert
                    Toolkit.getDefaultToolkit().beep();   // simple system beep sound
                    JOptionPane.showMessageDialog(this,
                            message.toString(),
                            "SYOS Stock Manager Alerts",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    System.out.println("✅ No urgent stock alerts at login.");
                }
            } catch (Exception e) {
                System.err.println("Alert error: " + e.getMessage());
            }
        });
    }
}
