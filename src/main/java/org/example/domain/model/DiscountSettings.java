package org.example.domain.model;

public class DiscountSettings {
    private final double value;
    private final boolean percentage;
    private final boolean enabled;

    public DiscountSettings(double value, boolean percentage, boolean enabled) {
        this.value = value;
        this.percentage = percentage;
        this.enabled = enabled;
    }

    public double getValue() { return value; }
    public boolean isPercentage() { return percentage; }
    public boolean isEnabled() { return enabled; }

    public static DiscountSettings none() {
        return new DiscountSettings(0.0, false, false);
    }
}
