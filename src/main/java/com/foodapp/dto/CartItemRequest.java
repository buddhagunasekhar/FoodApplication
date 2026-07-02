package com.foodapp.dto;

import jakarta.validation.constraints.NotNull;

// Used for both "add to cart" and "update cart quantity".
// Note: for /cart/update, quantity <= 0 removes the item (same as the old servlet).
public class CartItemRequest {

    @NotNull(message = "itemId is required")
    private Integer itemId;

    private int quantity = 1;

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
