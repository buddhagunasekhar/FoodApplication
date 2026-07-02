package com.foodapp.dto;

import com.foodapp.model.Order;
import com.foodapp.model.Payment;
import com.foodapp.model.Restaurant;

import java.util.List;

public class AdminDashboardResponse {
    private List<UserResponse> users;
    private List<Restaurant> restaurants;
    private List<Order> orders;
    private List<Payment> payments;
    private double revenue;

    public AdminDashboardResponse(List<UserResponse> users, List<Restaurant> restaurants,
                                  List<Order> orders, List<Payment> payments, double revenue) {
        this.users = users;
        this.restaurants = restaurants;
        this.orders = orders;
        this.payments = payments;
        this.revenue = revenue;
    }

    public List<UserResponse> getUsers() {
        return users;
    }

    public List<Restaurant> getRestaurants() {
        return restaurants;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public double getRevenue() {
        return revenue;
    }
}
