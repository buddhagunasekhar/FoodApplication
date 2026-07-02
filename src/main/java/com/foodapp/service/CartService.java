package com.foodapp.service;

import com.foodapp.exception.BadRequestException;
import com.foodapp.exception.ResourceNotFoundException;
import com.foodapp.model.FoodItem;
import com.foodapp.model.OrderItem;
import com.foodapp.repository.FoodItemRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

// Cart lives in the HttpSession, exactly like the old CartServlet -
// just exposed through REST endpoints instead of redirects to cart.jsp.
@Service
public class CartService {

	private static final String CART_ATTR = "cart";
	private static final String CART_RESTAURANT_ATTR = "cartRestaurantId";

	private final FoodItemRepository foodItemRepository;

	public CartService(FoodItemRepository foodItemRepository) {
		this.foodItemRepository = foodItemRepository;
	}

	@SuppressWarnings("unchecked")
	public Map<Integer, OrderItem> getCart(HttpSession session) {
		Map<Integer, OrderItem> cart = (Map<Integer, OrderItem>) session.getAttribute(CART_ATTR);
		if (cart == null) {
			cart = new LinkedHashMap<>();
			session.setAttribute(CART_ATTR, cart);
		}
		return cart;
	}

	public Integer getCartRestaurantId(HttpSession session) {
		return (Integer) session.getAttribute(CART_RESTAURANT_ATTR);
	}

	public void addItem(HttpSession session, int itemId, int quantity) {
		if (quantity < 1) quantity = 1;
		FoodItem fi = foodItemRepository.getItemById(itemId);
		if (fi == null) {
			throw new ResourceNotFoundException("Food item not found: " + itemId);
		}

		Map<Integer, OrderItem> cart = getCart(session);
		if (cart.containsKey(itemId)) {
			cart.get(itemId).setQuantity(cart.get(itemId).getQuantity() + quantity);
		} else {
			cart.put(itemId, new OrderItem(itemId, fi.getName(), quantity, fi.getPrice()));
		}
		session.setAttribute(CART_RESTAURANT_ATTR, fi.getRestaurantId());
		session.setAttribute(CART_ATTR, cart);
	}

	public void updateItem(HttpSession session, int itemId, int quantity) {
		Map<Integer, OrderItem> cart = getCart(session);
		if (quantity <= 0) {
			cart.remove(itemId);
		} else if (cart.containsKey(itemId)) {
			cart.get(itemId).setQuantity(quantity);
		} else {
			throw new BadRequestException("Item is not in the cart: " + itemId);
		}
		session.setAttribute(CART_ATTR, cart);
	}

	public void removeItem(HttpSession session, int itemId) {
		Map<Integer, OrderItem> cart = getCart(session);
		cart.remove(itemId);
		session.setAttribute(CART_ATTR, cart);
	}

	public void clear(HttpSession session) {
		getCart(session).clear();
		session.removeAttribute(CART_RESTAURANT_ATTR);
	}
}
