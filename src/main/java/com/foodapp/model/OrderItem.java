package com.foodapp.model;

public class OrderItem {
	private int itemId;
	private String itemName;
	private int quantity;
	private double unitPrice;

	public OrderItem() {
	}

	public OrderItem(int itemId, String itemName, int quantity, double unitPrice) {
		this.itemId = itemId;
		this.itemName = itemName;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	public int getItemId() {
		return itemId;
	}

	public void setItemId(int v) {
		itemId = v;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String v) {
		itemName = v;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int v) {
		quantity = v;
	}

	public double getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(double v) {
		unitPrice = v;
	}

	public double getSubtotal() {
		return quantity * unitPrice;
	}
}
