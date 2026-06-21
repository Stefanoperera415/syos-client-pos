package org.example.application.usecase;



import org.example.application.port.PosGateway;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ReportUseCase {
    private final PosGateway gateway;

    public ReportUseCase(PosGateway gateway) {
        this.gateway = gateway;
    }

    public String generateReports() {
        String response = gateway.generateReports();
        if (response == null || !response.startsWith("REPORTS|")) {
            return null;
        }

        byte[] decoded = Base64.getDecoder().decode(response.substring(8));
        return new String(decoded, StandardCharsets.UTF_8);
    }
}
