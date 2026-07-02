package com.foodapp.service;

import com.foodapp.dto.OrderPlacedResponse;
import com.foodapp.exception.BadRequestException;
import com.foodapp.model.Order;
import com.foodapp.model.OrderItem;
import com.foodapp.model.User;
import com.foodapp.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final CartService cartService;

	public OrderService(OrderRepository orderRepository, CartService cartService) {
		this.orderRepository = orderRepository;
		this.cartService = cartService;
	}

	// Header insert + batch item insert share one connection/transaction here,
	// same atomicity guarantee as the old DAO's manual commit/rollback.
	@Transactional
	public OrderPlacedResponse placeOrder(HttpSession session, User user, String deliveryAddressInput) {
		Map<Integer, OrderItem> cart = cartService.getCart(session);
		Integer restaurantId = cartService.getCartRestaurantId(session);

		if (cart.isEmpty() || restaurantId == null) {
			throw new BadRequestException("Your cart is empty.");
		}

		String deliveryAddress = (deliveryAddressInput != null && !deliveryAddressInput.trim().isEmpty())
				? deliveryAddressInput.trim()
				: (user.getAddress() != null ? user.getAddress() : "Not specified");

		double total = cart.values().stream().mapToDouble(OrderItem::getSubtotal).sum();

		Order order = new Order();
		order.setUserId(user.getUserId());
		order.setRestaurantId(restaurantId);
		order.setTotalAmount(total);
		order.setDeliveryAddress(deliveryAddress);
		order.setItems(new ArrayList<>(cart.values()));

		int orderId = orderRepository.insertOrderHeader(order);
		orderRepository.insertOrderItems(orderId, order.getItems());

		session.setAttribute("pendingOrderId", orderId);
		session.setAttribute("pendingOrderTotal", total);
		cartService.clear(session);

		return new OrderPlacedResponse(orderId, total);
	}

	public List<Order> getOrderHistory(int userId) {
		return orderRepository.getOrdersByUser(userId);
	}

	public List<Order> getAllOrders() {
		return orderRepository.getAllOrders();
	}

	public void updateStatus(int orderId, String status) {
		orderRepository.updateOrderStatus(orderId, status);
	}
}
