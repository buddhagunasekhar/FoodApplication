package com.foodapp.service;

import com.foodapp.dto.PendingPaymentResponse;
import com.foodapp.exception.BadRequestException;
import com.foodapp.model.Payment;
import com.foodapp.model.User;
import com.foodapp.repository.PaymentRepository;
import com.foodapp.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;

	public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
	}

	public PendingPaymentResponse getPendingPayment(HttpSession session) {
		Integer orderId = (Integer) session.getAttribute("pendingOrderId");
		Double total = (Double) session.getAttribute("pendingOrderTotal");
		if (orderId == null) {
			throw new BadRequestException("No pending order to pay for.");
		}
		return new PendingPaymentResponse(orderId, total != null ? total : 0.0);
	}

	@Transactional
	public String processPayment(HttpSession session, User user, String paymentMethodInput) {
		Integer orderId = (Integer) session.getAttribute("pendingOrderId");
		Double total = (Double) session.getAttribute("pendingOrderTotal");

		if (orderId == null) {
			throw new BadRequestException("No pending order to pay for.");
		}

		String paymentMethod = (paymentMethodInput != null && !paymentMethodInput.isBlank())
				? paymentMethodInput
				: "cash_on_delivery";

		String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
		String status = "cash_on_delivery".equals(paymentMethod) ? "success" : simulatePayment();

		Payment payment = new Payment();
		payment.setOrderId(orderId);
		payment.setUserId(user.getUserId());
		payment.setAmount(total != null ? total : 0.0);
		payment.setPaymentMethod(paymentMethod);
		payment.setPaymentStatus(status);
		payment.setTransactionId(txnId);

		paymentRepository.processPayment(payment);
		if ("success".equals(status)) {
			orderRepository.updateOrderStatus(orderId, "confirmed");
		}

		session.removeAttribute("pendingOrderId");
		session.removeAttribute("pendingOrderTotal");

		return status;
	}

	public List<Payment> getAllPayments() {
		return paymentRepository.getAllPayments();
	}

	public double getTotalRevenue() {
		return paymentRepository.getTotalRevenue();
	}

	private String simulatePayment() {
		return Math.random() < 0.9 ? "success" : "failed";
	}
}
