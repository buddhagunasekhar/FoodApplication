package com.foodapp.dto;

import com.foodapp.model.FoodItem;
import com.foodapp.model.Restaurant;

import java.util.List;
import java.util.Map;

public class MenuResponse {
    private Restaurant restaurant;
    private Map<String, List<FoodItem>> menu; // grouped by category, same as old MenuServlet

    public MenuResponse(Restaurant restaurant, Map<String, List<FoodItem>> menu) {
        this.restaurant = restaurant;
        this.menu = menu;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public Map<String, List<FoodItem>> getMenu() {
        return menu;
    }
}
