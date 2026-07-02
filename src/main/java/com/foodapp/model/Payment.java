package com.foodapp.model;

import java.sql.Timestamp;

public class Payment {
	private int paymentId;
	private int orderId;
	private int userId;
	private double amount;
	private String paymentMethod;
	private String paymentStatus;
	private String transactionId;
	private Timestamp paymentDate;

	public int getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(int v) {
		paymentId = v;
	}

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

	public double getAmount() {
		return amount;
	}

	public void setAmount(double v) {
		amount = v;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String v) {
		paymentMethod = v;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String v) {
		paymentStatus = v;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String v) {
		transactionId = v;
	}

	public Timestamp getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Timestamp v) {
		paymentDate = v;
	}
}
