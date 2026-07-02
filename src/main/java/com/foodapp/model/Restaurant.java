package com.foodapp.model;

import java.sql.Timestamp;

public class Restaurant {
	private int restaurantId;
	private String name;
	private String cuisineType;
	private String address;
	private String phone;
	private String imageUrl;
	private boolean active;
	private double rating;
	private Timestamp createdAt;

	public int getRestaurantId() {
		return restaurantId;
	}

	public void setRestaurantId(int v) {
		restaurantId = v;
	}

	public String getName() {
		return name;
	}

	public void setName(String v) {
		name = v;
	}

	public String getCuisineType() {
		return cuisineType;
	}

	public void setCuisineType(String v) {
		cuisineType = v;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String v) {
		address = v;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String v) {
		phone = v;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String v) {
		imageUrl = v;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean v) {
		active = v;
	}

	public double getRating() {
		return rating;
	}

	public void setRating(double v) {
		rating = v;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp v) {
		createdAt = v;
	}
}
