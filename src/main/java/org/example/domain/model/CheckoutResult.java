package org.example.domain.model;

public class CheckoutResult {
    private final boolean success;
    private final double serverFinalTotal;
    private final String rawResponse;

    public CheckoutResult(boolean success, double serverFinalTotal, String rawResponse) {
        this.success = success;
        this.serverFinalTotal = serverFinalTotal;
        this.rawResponse = rawResponse;
    }

    public boolean isSuccess() { return success; }
    public double getServerFinalTotal() { return serverFinalTotal; }
    public String getRawResponse() { return rawResponse; }
}
