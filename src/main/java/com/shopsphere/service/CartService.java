package com.shopsphere.service;

import com.shopsphere.model.CartItem;
import java.math.BigDecimal;
import java.util.List;

public interface CartService {
    void addProductToCart(Long userId, Long productId, int quantity);
    List<CartItem> getCartItems(Long userId);
    boolean updateCartItemQuantity(Long userId, Long cartItemId, int quantity);
    boolean removeProductFromCart(Long userId, Long cartItemId);
    boolean clearCart(Long userId);
    BigDecimal calculateCartSubtotal(Long userId);
}
