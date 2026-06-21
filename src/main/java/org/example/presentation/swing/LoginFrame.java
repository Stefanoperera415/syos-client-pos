package org.example.presentation.swing;

import org.example.application.usecase.AuthUseCase;
import org.example.application.usecase.PosUseCase;
import org.example.application.usecase.ReportUseCase;
import org.example.application.usecase.StockManagementUseCase;
import org.example.infrastructure.socket.SocketPosGateway;
import org.example.presentation.swing.ui.RoundedBorder;
import org.example.presentation.swing.util.UiStyles;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class LoginFrame extends JFrame {
    private final AuthUseCase authUseCase;
    private final PosUseCase posUseCase;
    private final StockManagementUseCase stockManagementUseCase;
    private final ReportUseCase reportUseCase;
    private final SocketPosGateway gateway;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    public LoginFrame(
            AuthUseCase authUseCase,
            PosUseCase posUseCase,
            StockManagementUseCase stockManagementUseCase,
            ReportUseCase reportUseCase,
            SocketPosGateway gateway
    ) {
        this.authUseCase = authUseCase;
        this.posUseCase = posUseCase;
        this.stockManagementUseCase = stockManagementUseCase;
        this.reportUseCase = reportUseCase;
        this.gateway = gateway;

        setTitle("SYOS - Synex Outlet Store");
        setSize(440, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UiStyles.BG);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics;
                GradientPaint gp = new GradientPaint(0, 0, UiStyles.BLUE, getWidth(), getHeight(), UiStyles.BLUE_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(440, 140));
        header.setLayout(new GridBagLayout());

        JLabel logo = new JLabel("SYOS", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 46));
        logo.setForeground(Color.WHITE);
        header.add(logo);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiStyles.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(UiStyles.BORDER, 1, 16),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Sign in to your account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        card.add(new JLabel("Role"), gbc);
        roleCombo = new JComboBox<>(new String[]{"Cashier", "Stock Manager"});
        gbc.gridx = 1;
        card.add(roleCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("Username"), gbc);
        usernameField = UiStyles.textField(18);
        gbc.gridx = 1;
        card.add(usernameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(new JLabel("Password"), gbc);
        passwordField = new JPasswordField(18);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(UiStyles.BORDER, 1, 8),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        JButton loginButton = UiStyles.button("LOGIN", UiStyles.BLUE);
        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ENTER) {
                    attemptLogin();
                }
            }
        });

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.ipady = 8;
        card.add(loginButton, gbc);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UiStyles.BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        outer.add(card, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(outer, BorderLayout.CENTER);
    }

    private void attemptLogin() {
        String role = (String) roleCombo.getSelectedItem();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Disable all inputs while connecting so the UI stays responsive
        // and the user cannot double-submit
        usernameField.setEnabled(false);
        passwordField.setEnabled(false);
        roleCombo.setEnabled(false);
        setAllButtonsEnabled(false);

        // Run ALL blocking network I/O off the EDT to prevent UI freeze
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                if (!authUseCase.connect()) {
                    return "CONNECTION_FAILED";
                }
                return authUseCase.login(username, password, role);
            }

            @Override
            protected void done() {
                // Always re-enable on EDT
                usernameField.setEnabled(true);
                passwordField.setEnabled(true);
                roleCombo.setEnabled(true);
                setAllButtonsEnabled(true);

                try {
                    String response = get();

                    if ("CONNECTION_FAILED".equals(response)) {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Cannot connect to server!", "Connection Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (response != null && response.startsWith("LOGIN_SUCCESS")) {
                        dispose();
                        MainGUI mainGUI = new MainGUI(role, username, posUseCase,
                                stockManagementUseCase, reportUseCase, (SocketPosGateway) gateway);
                        mainGUI.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Invalid username, password or role.\n\n" + response,
                                "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Unexpected error: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setAllButtonsEnabled(boolean enabled) {
        for (Component c : getAllComponents(getContentPane())) {
            if (c instanceof JButton) c.setEnabled(enabled);
        }
    }

    private List<Component> getAllComponents(Container container) {
        List<Component> list = new ArrayList<>();
        for (Component c : container.getComponents()) {
            list.add(c);
            if (c instanceof Container) list.addAll(getAllComponents((Container) c));
        }
        return list;
    }
}