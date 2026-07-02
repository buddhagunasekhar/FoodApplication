package com.foodapp.dto;

public class PlaceOrderRequest {

    // Optional - falls back to the user's saved address, same as before
    private String deliveryAddress;

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}
