package com.foodapp.service;

import com.foodapp.dto.AdminDashboardResponse;
import com.foodapp.dto.UserResponse;
import com.foodapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

	private final UserRepository userRepository;
	private final RestaurantService restaurantService;
	private final OrderService orderService;
	private final PaymentService paymentService;

	public AdminService(UserRepository userRepository, RestaurantService restaurantService,
			OrderService orderService, PaymentService paymentService) {
		this.userRepository = userRepository;
		this.restaurantService = restaurantService;
		this.orderService = orderService;
		this.paymentService = paymentService;
	}

	public AdminDashboardResponse getDashboard() {
		List<UserResponse> users = userRepository.getAllUsers().stream()
				.map(UserResponse::from)
				.toList();

		return new AdminDashboardResponse(
				users,
				restaurantService.listAllForAdmin(),
				orderService.getAllOrders(),
				paymentService.getAllPayments(),
				paymentService.getTotalRevenue()
		);
	}
}
