package org.example.client;

import org.example.application.port.PosGateway;
import org.example.application.usecase.AuthUseCase;
import org.example.application.usecase.PosUseCase;
import org.example.application.usecase.ReportUseCase;
import org.example.application.usecase.StockManagementUseCase;
import org.example.domain.service.DiscountCalculator;
import org.example.infrastructure.socket.ClientSocketHandler;
import org.example.infrastructure.socket.SocketPosGateway;
import org.example.presentation.swing.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        ClientSocketHandler socketHandler = new ClientSocketHandler();
        PosGateway gateway = new SocketPosGateway(socketHandler);

        AuthUseCase authUseCase = new AuthUseCase(gateway);
        PosUseCase posUseCase = new PosUseCase(gateway, new DiscountCalculator());
        StockManagementUseCase stockManagementUseCase = new StockManagementUseCase(gateway);
        ReportUseCase reportUseCase = new ReportUseCase(gateway);

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(
                    authUseCase,
                    posUseCase,
                    stockManagementUseCase,
                    reportUseCase,
                    (SocketPosGateway) gateway          // ← cast + correct variable
            );
            loginFrame.setVisible(true);
        });
    }
}