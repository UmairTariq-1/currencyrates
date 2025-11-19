package com.example.currencyrates;

/**
 * Simple model to store a single currency rate.
 */
public class CurrencyRate {

    private final String currencyCode;
    private final double rate;

    public CurrencyRate(String currencyCode, double rate) {
        this.currencyCode = currencyCode;
        this.rate = rate;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public double getRate() {
        return rate;
    }

    /**
     * Format used in ListView: "USD – 1.2345".
     */
    @Override
    public String toString() {
        return currencyCode + " - " + String.format("%.4f", rate);
    }
}
