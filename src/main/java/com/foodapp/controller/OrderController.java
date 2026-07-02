package com.foodapp.controller;

import com.foodapp.dto.OrderPlacedResponse;
import com.foodapp.dto.PlaceOrderRequest;
import com.foodapp.model.Order;
import com.foodapp.model.User;
import com.foodapp.service.OrderService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	// Places an order from whatever is currently in the session cart,
	// then leaves a "pending order" in the session for /api/payment to pick up.
	@PostMapping
	public ResponseEntity<OrderPlacedResponse> placeOrder(@RequestBody(required = false) PlaceOrderRequest req,
			HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		String deliveryAddress = req != null ? req.getDeliveryAddress() : null;
		return ResponseEntity.ok(orderService.placeOrder(session, user, deliveryAddress));
	}

	@GetMapping
	public ResponseEntity<List<Order>> myOrders(HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		return ResponseEntity.ok(orderService.getOrderHistory(user.getUserId()));
	}
}
