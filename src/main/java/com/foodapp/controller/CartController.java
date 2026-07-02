package com.foodapp.controller;

import com.foodapp.dto.ApiResponse;
import com.foodapp.dto.CartItemRequest;
import com.foodapp.dto.CartResponse;
import com.foodapp.model.User;
import com.foodapp.service.CartService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public ResponseEntity<CartResponse> viewCart(HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		return ResponseEntity.ok(new CartResponse(cartService.getCart(session).values(),
				cartService.getCartRestaurantId(session)));
	}

	@PostMapping("/add")
	public ResponseEntity<CartResponse> addItem(@Valid @RequestBody CartItemRequest req, HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		cartService.addItem(session, req.getItemId(), req.getQuantity());
		return ResponseEntity.ok(new CartResponse(cartService.getCart(session).values(),
				cartService.getCartRestaurantId(session)));
	}

	@PostMapping("/update")
	public ResponseEntity<CartResponse> updateItem(@Valid @RequestBody CartItemRequest req, HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		cartService.updateItem(session, req.getItemId(), req.getQuantity());
		return ResponseEntity.ok(new CartResponse(cartService.getCart(session).values(),
				cartService.getCartRestaurantId(session)));
	}

	@PostMapping("/remove/{itemId}")
	public ResponseEntity<CartResponse> removeItem(@PathVariable int itemId, HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		cartService.removeItem(session, itemId);
		return ResponseEntity.ok(new CartResponse(cartService.getCart(session).values(),
				cartService.getCartRestaurantId(session)));
	}

	@PostMapping("/clear")
	public ResponseEntity<ApiResponse<Void>> clear(HttpSession session) {
		User user = SessionUtil.requireLogin(session);
		cartService.clear(session);
		return ResponseEntity.ok(ApiResponse.ok("Cart cleared."));
	}
}
