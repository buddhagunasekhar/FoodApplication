package com.foodapp.service;

import com.foodapp.exception.ResourceNotFoundException;
import com.foodapp.model.Restaurant;
import com.foodapp.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestaurantService {

	private final RestaurantRepository restaurantRepository;

	public RestaurantService(RestaurantRepository restaurantRepository) {
		this.restaurantRepository = restaurantRepository;
	}

	public List<Restaurant> listRestaurants(String keyword) {
		if (keyword != null && !keyword.isBlank()) {
			return restaurantRepository.searchRestaurants(keyword);
		}
		return restaurantRepository.getAllActiveRestaurants();
	}

	public List<Restaurant> listAllForAdmin() {
		return restaurantRepository.getAllRestaurants();
	}

	public Restaurant getById(int id) {
		Restaurant r = restaurantRepository.getRestaurantById(id);
		if (r == null) {
			throw new ResourceNotFoundException("Restaurant not found: " + id);
		}
		return r;
	}

	public int addRestaurant(Restaurant r) {
		return restaurantRepository.addRestaurant(r);
	}

	// Soft delete: deactivates restaurant + its food items, keeps order history intact
	@Transactional
	public void deleteRestaurant(int restaurantId) {
		restaurantRepository.deactivateFoodItemsForRestaurant(restaurantId);
		restaurantRepository.setRestaurantActive(restaurantId, false);
	}

	@Transactional
	public void restoreRestaurant(int restaurantId) {
		restaurantRepository.setRestaurantActive(restaurantId, true);
		restaurantRepository.activateFoodItemsForRestaurant(restaurantId);
	}
}
