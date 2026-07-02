package com.foodapp.model;

public class FoodItem {
	private int itemId;
	private int restaurantId;
	private String name;
	private String description;
	private double price;
	private String category;
	private String imageUrl;
	private boolean available;

	public int getItemId() {
		return itemId;
	}

	public void setItemId(int id) {
		this.itemId = id;
	}

	public int getRestaurantId() {
		return restaurantId;
	}

	public void setRestaurantId(int id) {
		this.restaurantId = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String n) {
		this.name = n;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String d) {
		this.description = d;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double p) {
		this.price = p;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String c) {
		this.category = c;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String u) {
		this.imageUrl = u;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean a) {
		this.available = a;
	}
}
