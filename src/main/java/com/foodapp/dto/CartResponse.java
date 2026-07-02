package com.foodapp.dto;

import com.foodapp.model.OrderItem;

import java.util.Collection;
import java.util.List;

public class CartResponse {
    private List<OrderItem> items;
    private double total;
    private Integer restaurantId;

    public CartResponse(Collection<OrderItem> items, Integer restaurantId) {
        this.items = List.copyOf(items);
        this.restaurantId = restaurantId;
        this.total = items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    public Integer getRestaurantId() {
        return restaurantId;
    }
}
