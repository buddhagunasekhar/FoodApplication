package com.foodapp.dto;

public class OrderPlacedResponse {
    private int orderId;
    private double total;
    private String message = "Order placed. Proceed to payment.";

    public OrderPlacedResponse(int orderId, double total) {
        this.orderId = orderId;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getTotal() {
        return total;
    }

    public String getMessage() {
        return message;
    }
}
