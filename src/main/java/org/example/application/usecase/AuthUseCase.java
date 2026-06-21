package org.example.application.usecase;


import org.example.application.port.PosGateway;

public class AuthUseCase {
    private final PosGateway gateway;

    public AuthUseCase(PosGateway gateway) {
        this.gateway = gateway;
    }

    public boolean connect() {
        return gateway.connect();
    }

    public String login(String username, String password, String role) {
        return gateway.login(username, password, role);
    }
}
