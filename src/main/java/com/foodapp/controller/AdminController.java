package com.foodapp.controller;

import com.foodapp.dto.*;
import com.foodapp.model.FoodItem;
import com.foodapp.model.Restaurant;
import com.foodapp.service.AdminService;
import com.foodapp.service.FoodItemService;
import com.foodapp.service.OrderService;
import com.foodapp.service.RestaurantService;
import com.foodapp.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final RestaurantService restaurantService;
    private final FoodItemService foodItemService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, RestaurantService restaurantService,
                           FoodItemService foodItemService, OrderService orderService) {
        this.adminService = adminService;
        this.restaurantService = restaurantService;
        this.foodItemService = foodItemService;
        this.orderService = orderService;
    }

    // Same data the old AdminServlet.doGet loaded for admin.jsp:
    // all users, all restaurants, all orders, all payments, total revenue.
    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> dashboard(HttpSession session) {
        SessionUtil.requireAdmin(session);
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @PostMapping("/orders/status")
    public ResponseEntity<ApiResponse<Void>> updateOrderStatus(@Valid @RequestBody UpdateOrderStatusRequest req,
                                                               HttpSession session) {
        SessionUtil.requireAdmin(session);
        orderService.updateStatus(req.getOrderId(), req.getStatus());
        return ResponseEntity.ok(ApiResponse.ok("Order status updated."));
    }

    @PostMapping("/restaurants")
    public ResponseEntity<ApiResponse<Integer>> addRestaurant(@Valid @RequestBody AddRestaurantRequest req,
                                                              HttpSession session) {
        SessionUtil.requireAdmin(session);

        Restaurant r = new Restaurant();
        r.setName(req.getName());
        r.setCuisineType(req.getCuisineType());
        r.setAddress(req.getAddress());
        r.setPhone(req.getPhone());
        r.setImageUrl(req.getImageUrl());

        int id = restaurantService.addRestaurant(r);
        return ResponseEntity.ok(ApiResponse.ok("Restaurant added.", id));
    }

    @PostMapping("/restaurants/{id}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(@PathVariable int id, HttpSession session) {
        SessionUtil.requireAdmin(session);
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.ok(ApiResponse.ok("Restaurant deactivated."));
    }

    @PostMapping("/restaurants/{id}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreRestaurant(@PathVariable int id, HttpSession session) {
        SessionUtil.requireAdmin(session);
        restaurantService.restoreRestaurant(id);
        return ResponseEntity.ok(ApiResponse.ok("Restaurant restored."));
    }

    @PostMapping("/food-items")
    public ResponseEntity<ApiResponse<Integer>> addFoodItem(@Valid @RequestBody AddFoodItemRequest req,
                                                            HttpSession session) {
        SessionUtil.requireAdmin(session);

        FoodItem fi = new FoodItem();
        fi.setRestaurantId(req.getRestaurantId());
        fi.setName(req.getName());
        fi.setDescription(req.getDescription());
        fi.setPrice(req.getPrice());
        fi.setCategory(req.getCategory());
        fi.setImageUrl(req.getImageUrl());

        int id = foodItemService.addFoodItem(fi);
        return ResponseEntity.ok(ApiResponse.ok("Food item added.", id));
    }

    @PostMapping("/food-items/{id}/remove")
    public ResponseEntity<ApiResponse<Void>> removeFoodItem(@PathVariable int id, HttpSession session) {
        SessionUtil.requireAdmin(session);
        foodItemService.removeFoodItem(id);
        return ResponseEntity.ok(ApiResponse.ok("Food item removed."));
    }

    @PostMapping("/food-items/{id}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreFoodItem(@PathVariable int id, HttpSession session) {
        SessionUtil.requireAdmin(session);
        foodItemService.restoreFoodItem(id);
        return ResponseEntity.ok(ApiResponse.ok("Food item restored."));
    }

    // All items for a restaurant including unavailable ones - useful for an
    // admin "manage menu" screen (the public /api/menu/{id} only shows available items).
    @GetMapping("/restaurants/{restaurantId}/food-items")
    public ResponseEntity<java.util.List<FoodItem>> allFoodItems(@PathVariable int restaurantId, HttpSession session) {
        SessionUtil.requireAdmin(session);
        return ResponseEntity.ok(foodItemService.getAllItemsForAdmin(restaurantId));
    }
}
