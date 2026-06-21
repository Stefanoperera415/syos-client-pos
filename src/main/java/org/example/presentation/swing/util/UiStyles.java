package org.example.presentation.swing.util;

import javax.swing.*;
import java.awt.*;

public final class UiStyles {
    private UiStyles() {}

    public static final Color BG = new Color(0xF7F8FC);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(0xE8EAF0);
    public static final Color BLUE = new Color(0x2563EB);
    public static final Color BLUE_DARK = new Color(0x1D4ED8);
    public static final Color GREEN = new Color(0x16A34A);
    public static final Color RED = new Color(0xDC2626);
    public static final Color SLATE = new Color(0x475569);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(BODY);
        field.setBackground(new Color(0xF8FAFC));
        field.setBorder(BorderFactory.createCompoundBorder(
                new org.example.presentation.swing.ui.RoundedBorder(BORDER, 1, 8),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(BODY);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
