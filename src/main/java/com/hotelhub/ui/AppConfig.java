package com.hotelhub.ui;

public class AppConfig {
    private String paymentProvider = "PayFast";
    public String getPaymentProvider() { return paymentProvider; }
    public void setPaymentProvider(String p) { this.paymentProvider = p; }
}