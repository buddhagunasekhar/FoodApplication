package com.foodapp.dto;

public class PendingPaymentResponse {
    private int orderId;
    private double total;

    public PendingPaymentResponse(int orderId, double total) {
        this.orderId = orderId;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getTotal() {
        return total;
    }
}
