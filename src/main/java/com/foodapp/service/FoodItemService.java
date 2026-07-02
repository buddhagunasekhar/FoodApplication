package com.foodapp.service;

import com.foodapp.exception.ResourceNotFoundException;
import com.foodapp.model.FoodItem;
import com.foodapp.repository.FoodItemRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FoodItemService {

	private final FoodItemRepository foodItemRepository;

	public FoodItemService(FoodItemRepository foodItemRepository) {
		this.foodItemRepository = foodItemRepository;
	}

	public List<FoodItem> getAvailableItems(int restaurantId) {
		return foodItemRepository.getItemsByRestaurant(restaurantId);
	}

	public List<FoodItem> getAllItemsForAdmin(int restaurantId) {
		return foodItemRepository.getAllItemsByRestaurant(restaurantId);
	}

	// Groups items by category - same behavior as the old MenuServlet
	public Map<String, List<FoodItem>> groupByCategory(List<FoodItem> items) {
		Map<String, List<FoodItem>> menu = new LinkedHashMap<>();
		for (FoodItem item : items) {
			menu.computeIfAbsent(item.getCategory(), k -> new java.util.ArrayList<>()).add(item);
		}
		return menu;
	}

	public FoodItem getById(int itemId) {
		FoodItem item = foodItemRepository.getItemById(itemId);
		if (item == null) {
			throw new ResourceNotFoundException("Food item not found: " + itemId);
		}
		return item;
	}

	public int addFoodItem(FoodItem item) {
		return foodItemRepository.addFoodItem(item);
	}

	public void removeFoodItem(int itemId) {
		foodItemRepository.toggleFoodItem(itemId, 0);
	}

	public void restoreFoodItem(int itemId) {
		foodItemRepository.toggleFoodItem(itemId, 1);
	}
}
