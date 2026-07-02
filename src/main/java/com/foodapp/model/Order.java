package com.foodapp.model;

import java.sql.Timestamp;
import java.util.List;

public class Order {
	private int orderId;
	private int userId;
	private int restaurantId;
	private double totalAmount;
	private String deliveryAddress;
	private String status;
	private Timestamp orderDate;
	private String restaurantName;
	private List<OrderItem> items;

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int v) {
		orderId = v;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int v) {
		userId = v;
	}

	public int getRestaurantId() {
		return restaurantId;
	}

	public void setRestaurantId(int v) {
		restaurantId = v;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double v) {
		totalAmount = v;
	}

	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public void setDeliveryAddress(String v) {
		deliveryAddress = v;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String v) {
		status = v;
	}

	public Timestamp getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(Timestamp v) {
		orderDate = v;
	}

	public String getRestaurantName() {
		return restaurantName;
	}

	public void setRestaurantName(String v) {
		restaurantName = v;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> v) {
		items = v;
	}
}
