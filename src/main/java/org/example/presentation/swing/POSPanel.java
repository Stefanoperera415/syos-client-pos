package org.example.presentation.swing;

import org.example.application.usecase.PosUseCase;
import org.example.domain.model.CartItem;
import org.example.domain.model.CartTotals;
import org.example.domain.model.CheckoutResult;
import org.example.domain.model.DiscountSettings;
import org.example.presentation.swing.ui.RoundedBorder;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class POSPanel extends JPanel {
    private final PosUseCase posUseCase;
    private final String role;
    private final List<CartItem> cartItems = new ArrayList<>();

    private DefaultTableModel cartModel;
    private JTextField itemCodeField;
    private JSpinner quantitySpinner;
    private JLabel subtotalLabel, discountLabel, finalTotalLabel, itemCountLabel;
    private JTextField cashTenderedField;
    private JTable cartTable;

    private DiscountSettings globalDiscount = DiscountSettings.none();

    private static final Color BG          = new Color(0xF7F8FC);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color BORDER_CLR  = new Color(0xE8EAF0);
    private static final Color BLUE        = new Color(0x2563EB);
    private static final Color GREEN       = new Color(0x16A34A);
    private static final Color RED         = new Color(0xDC2626);
    private static final Color RED_LIGHT   = new Color(0xFEF2F2);
    private static final Color SLATE       = new Color(0x475569);

    private static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);

    public POSPanel(PosUseCase posUseCase, String role) {
        this.posUseCase = posUseCase;
        this.role = role;

        setLayout(new BorderLayout(12, 12));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        initUI();
        updateTotalsPreview();
        if (posUseCase != null) {

        }
    }

    private void initUI() {
        JLabel pageTitle = new JLabel("Point of Sale");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(new Color(0x1E293B));
        pageTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 12),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        JLabel codeLabel = new JLabel("Item Code");
        codeLabel.setFont(FONT_LABEL);
        codeLabel.setForeground(SLATE);
        topBar.add(codeLabel);

        itemCodeField = styledTextField(14);
        topBar.add(itemCodeField);
        topBar.add(Box.createRigidArea(new Dimension(8, 0)));

        JLabel qtyLabel = new JLabel("Qty");
        qtyLabel.setFont(FONT_LABEL);
        qtyLabel.setForeground(SLATE);
        topBar.add(qtyLabel);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        quantitySpinner.setFont(FONT_BODY);
        quantitySpinner.setPreferredSize(new Dimension(70, 34));
        topBar.add(quantitySpinner);

        topBar.add(Box.createRigidArea(new Dimension(8, 0)));
        topBar.add(accentButton("＋  Add to Cart", BLUE, e -> addItemToCart()));

        JPanel titleAndTop = new JPanel(new BorderLayout(0, 10));
        titleAndTop.setOpaque(false);
        titleAndTop.add(pageTitle, BorderLayout.NORTH);
        titleAndTop.add(topBar, BorderLayout.CENTER);
        add(titleAndTop, BorderLayout.NORTH);

        JPanel centreRow = new JPanel(new BorderLayout(14, 0));
        centreRow.setOpaque(false);

        String[] cols = {"Item Code", "Item Name", "Qty", "Unit Price (Rs.)", "Total (Rs.)"};
        cartModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = styledTable(cartModel, BLUE);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 10),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        scroll.getViewport().setBackground(CARD_BG);

        centreRow.add(scroll, BorderLayout.CENTER);

        // Order Discount panel removed from here.
        // Stock Manager will no longer see the left-side Order Discount card.
        centreRow.add(buildSidePanel(), BorderLayout.EAST);

        add(centreRow, BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        itemCodeField.addActionListener(event -> addItemToCart());
    }

    public void onGlobalDiscountUpdated() {
        SwingUtilities.invokeLater(() -> {
            globalDiscount = posUseCase.getGlobalDiscount();
            updateTotalsPreview();
            System.out.println("🔄 POSPanel: Global discount refreshed live");
        });
    }



    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(160, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        itemCountLabel = new JLabel("Items: 0", SwingConstants.CENTER);
        itemCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        itemCountLabel.setForeground(new Color(0x1E293B));
        itemCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        itemCountLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        panel.add(itemCountLabel);

        JButton clearBtn = new JButton("🗑  Clear Cart");
        clearBtn.setFont(FONT_BODY);
        clearBtn.setBackground(RED_LIGHT);
        clearBtn.setForeground(RED);
        clearBtn.setBorderPainted(false);
        clearBtn.setOpaque(true);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.setPreferredSize(new Dimension(148, 38));
        clearBtn.setMaximumSize(new Dimension(148, 38));
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        clearBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                clearBtn.setBackground(new Color(0xFECACA));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                clearBtn.setBackground(RED_LIGHT);
            }
        });

        clearBtn.addActionListener(event -> clearCart());
        panel.add(clearBtn);

        return panel;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 12),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JPanel totals = new JPanel(new GridLayout(3, 1, 0, 6));
        totals.setOpaque(false);

        subtotalLabel = totalsLine("Subtotal:", "Rs. 0.00", new Color(0x334155), 16, Font.PLAIN);
        discountLabel = totalsLine("Discount:", "Rs. 0.00", RED, 16, Font.PLAIN);
        finalTotalLabel = totalsLine("Final Total:", "Rs. 0.00", GREEN, 24, Font.BOLD);

        totals.add(subtotalLabel);
        totals.add(discountLabel);
        totals.add(finalTotalLabel);

        bar.add(totals, BorderLayout.WEST);

        JPanel cashRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        cashRow.setOpaque(false);

        JLabel cashLbl = new JLabel("Cash Tendered  Rs.");
        cashLbl.setFont(FONT_BODY);
        cashLbl.setForeground(SLATE);

        cashTenderedField = styledTextField(10);
        cashTenderedField.setText("0.0");

        cashRow.add(cashLbl);
        cashRow.add(cashTenderedField);

        bar.add(cashRow, BorderLayout.CENTER);

        JButton checkoutBtn = accentButton("✔  Tender & Checkout", GREEN, e -> checkout());
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        checkoutBtn.setPreferredSize(new Dimension(240, 52));

        bar.add(checkoutBtn, BorderLayout.EAST);

        return bar;
    }

    private JTextField styledTextField(int cols) {
        JTextField field = new JTextField(cols);
        field.setFont(FONT_BODY);
        field.setBackground(new Color(0xF8FAFC));
        field.setForeground(new Color(0x1E293B));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 1, 8),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton accentButton(String text, Color bg, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY);
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(bg.darker());
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(bg);
            }
        });

        button.addActionListener(actionListener);
        return button;
    }

    private JLabel totalsLine(String label, String value, Color foreground, int size, int style) {
        JLabel line = new JLabel(label + "      " + value);
        line.setFont(new Font("Segoe UI", style, size));
        line.setForeground(foreground);
        return line;
    }

    private JTable styledTable(DefaultTableModel model, Color accent) {
        JTable table = new JTable(model);
        table.setFont(FONT_SMALL);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_CLR);
        table.setSelectionBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
        table.setSelectionForeground(new Color(0x1E293B));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(CARD_BG);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focus,
                    int row,
                    int column
            ) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);

                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(selected
                        ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30)
                        : (row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC))
                );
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

    private void addItemToCart() {
        String code = itemCodeField.getText().trim().toUpperCase();

        if (code.isEmpty()) {
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();

        CartItem item = posUseCase.addItemToCart(code, quantity);

        if (item == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "❌ Item not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        cartItems.add(item);

        cartModel.addRow(new Object[]{
                item.getItemCode(),
                item.getItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        });

        itemCodeField.setText("");
        quantitySpinner.setValue(1);
        itemCodeField.requestFocus();

        updateTotalsPreview();
    }

    private void clearCart() {
        cartItems.clear();
        cartModel.setRowCount(0);
        updateTotalsPreview();
    }

    private void updateTotalsPreview() {
        // Global discount is still fetched from the server.
        // The removed part was only the manual order discount panel.
        globalDiscount = posUseCase.getGlobalDiscount();

        CartTotals totals = posUseCase.calculateTotals(
                cartItems,
                globalDiscount,
                DiscountSettings.none()
        );

        subtotalLabel.setText("Subtotal:      Rs. " + String.format("%.2f", totals.getSubtotal()));
        discountLabel.setText("Discount:      Rs. " + String.format("%.2f", totals.getDiscountAmount()));
        finalTotalLabel.setText("Final Total:   Rs. " + String.format("%.2f", totals.getFinalTotal()));
        itemCountLabel.setText("Items: " + totals.getTotalQuantity());
    }

    private void checkout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cart is empty!",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        CartTotals totals = posUseCase.calculateTotals(
                cartItems,
                globalDiscount,
                DiscountSettings.none()
        );

        double cash = parseDouble(cashTenderedField.getText());

        if (cash < totals.getFinalTotal()) {
            JOptionPane.showMessageDialog(
                    this,
                    "❌ Insufficient cash!\nFinal Total: Rs. " + String.format("%.2f", totals.getFinalTotal()),
                    "Payment Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        CheckoutResult result = posUseCase.checkout(
                cartItems,
                cash,
                DiscountSettings.none()
        );

        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(
                    this,
                    "✅ Sale Completed Successfully!\n\n" +
                            "Subtotal:     Rs. " + String.format("%.2f", totals.getSubtotal()) + "\n" +
                            "Discount:     Rs. " + String.format("%.2f", totals.getDiscountAmount()) + "\n" +
                            "Final Total:  Rs. " + String.format("%.2f", result.getServerFinalTotal()) + "\n" +
                            "Cash:         Rs. " + String.format("%.2f", cash) + "\n" +
                            "Change:       Rs. " + String.format("%.2f", cash - result.getServerFinalTotal()) + "\n\n" +
                            "Thank you for shopping at SYOS!",
                    "Payment Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearCart();
            cashTenderedField.setText("0.0");
            updateTotalsPreview();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Checkout failed:\n" + result.getRawResponse(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception exception) {
            return 0.0;
        }
    }
}