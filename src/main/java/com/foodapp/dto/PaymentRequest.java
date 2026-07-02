package com.foodapp.dto;

public class PaymentRequest {

    // e.g. "cash_on_delivery", "card", "upi" - defaults to cash_on_delivery
    private String paymentMethod;

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
