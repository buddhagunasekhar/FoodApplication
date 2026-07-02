package com.foodapp.controller;

import com.foodapp.model.Restaurant;
import com.foodapp.service.RestaurantService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

	private final RestaurantService restaurantService;

	public RestaurantController(RestaurantService restaurantService) {
		this.restaurantService = restaurantService;
	}

	@GetMapping
	public ResponseEntity<List<Restaurant>> list(
			@RequestParam(value = "search", required = false) String search,
			HttpSession session) {
		SessionUtil.requireLogin(session);
		return ResponseEntity.ok(restaurantService.listRestaurants(search));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Restaurant> getById(@PathVariable int id, HttpSession session) {
		SessionUtil.requireLogin(session);
		return ResponseEntity.ok(restaurantService.getById(id));
	}
}
