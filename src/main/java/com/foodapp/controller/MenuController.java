package com.foodapp.controller;

import com.foodapp.dto.MenuResponse;
import com.foodapp.model.FoodItem;
import com.foodapp.model.Restaurant;
import com.foodapp.service.FoodItemService;
import com.foodapp.service.RestaurantService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

	private final RestaurantService restaurantService;
	private final FoodItemService foodItemService;

	public MenuController(RestaurantService restaurantService, FoodItemService foodItemService) {
		this.restaurantService = restaurantService;
		this.foodItemService = foodItemService;
	}

	@GetMapping("/{restaurantId}")
	public ResponseEntity<MenuResponse> getMenu(@PathVariable int restaurantId, HttpSession session) {
		SessionUtil.requireLogin(session);

		Restaurant restaurant = restaurantService.getById(restaurantId);
		List<FoodItem> items = foodItemService.getAvailableItems(restaurantId);

		return ResponseEntity.ok(new MenuResponse(restaurant, foodItemService.groupByCategory(items)));
	}
}
