package com.foodapp.controller;

import com.foodapp.dto.PaymentRequest;
import com.foodapp.dto.PendingPaymentResponse;
import com.foodapp.model.User;
import com.foodapp.service.PaymentService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	// Mirrors the old PaymentServlet.doGet - tells the client what order/amount
	// is waiting for payment, so a payment form can be shown.
	@GetMapping("/pending")
	public ResponseEntity<PendingPaymentResponse> pending(HttpSession session) {
		SessionUtil.requireLogin(session);
		return ResponseEntity.ok(paymentService.getPendingPayment(session));
	}

	@PostMapping
	public ResponseEntity<Map<String, Object>> pay(@RequestBody(required = false) PaymentRequest req, HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		String method = req != null ? req.getPaymentMethod() : null;
		String status = paymentService.processPayment(session, user, method);
		return ResponseEntity.ok(Map.of("status", status));
	}
}
