package com.shopsphere.service.impl;

import com.shopsphere.dao.CartDAO;
import com.shopsphere.dao.CartItemDAO;
import com.shopsphere.dao.ProductDAO;
import com.shopsphere.exception.InsufficientStockException;
import com.shopsphere.exception.ProductNotFoundException;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Cart;
import com.shopsphere.model.CartItem;
import com.shopsphere.model.Product;
import com.shopsphere.service.CartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class CartServiceImpl implements CartService {

    private final CartDAO cartDAO;
    private final CartItemDAO cartItemDAO;
    private final ProductDAO productDAO;

    public CartServiceImpl(CartDAO cartDAO, CartItemDAO cartItemDAO, ProductDAO productDAO) {
        this.cartDAO = cartDAO;
        this.cartItemDAO = cartItemDAO;
        this.productDAO = productDAO;
    }

    private Cart getOrCreateUserCart(Long userId) throws SQLException {
        Cart cart = cartDAO.findByUserId(userId);
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cart = cartDAO.create(cart);
        }
        return cart;
    }

    @Override
    public void addProductToCart(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new ShopSphereException("Quantity must be greater than zero.");
        }
        try {
            Product product = productDAO.findById(productId);
            if (product == null || !product.isActive()) {
                throw new ProductNotFoundException("Product not found or inactive.");
            }
            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException("Insufficient stock. Available: " + product.getStockQuantity());
            }

            Cart cart = getOrCreateUserCart(userId);
            CartItem existingItem = cartItemDAO.findByCartAndProduct(cart.getId(), productId);

            if (existingItem != null) {
                int newQty = existingItem.getQuantity() + quantity;
                if (product.getStockQuantity() < newQty) {
                    throw new InsufficientStockException("Insufficient stock. Adding would exceed available stock (" + product.getStockQuantity() + ").");
                }
                existingItem.setQuantity(newQty);
                cartItemDAO.update(existingItem);
            } else {
                CartItem item = new CartItem();
                item.setCartId(cart.getId());
                item.setProductId(productId);
                item.setQuantity(quantity);
                cartItemDAO.create(item);
            }
        } catch (SQLException e) {
            throw new ShopSphereException("Database error adding product to cart.", e);
        }
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        try {
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                return Collections.emptyList();
            }
            return cartItemDAO.findByCartId(cart.getId());
        } catch (SQLException e) {
            throw new ShopSphereException("Database error fetching cart items.", e);
        }
    }

    @Override
    public boolean updateCartItemQuantity(Long userId, Long cartItemId, int quantity) {
        if (quantity < 0) {
            throw new ShopSphereException("Quantity cannot be negative.");
        }
        try {
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                throw new ShopSphereException("User cart does not exist.");
            }

            CartItem item = cartItemDAO.findById(cartItemId);
            if (item == null || !item.getCartId().equals(cart.getId())) {
                throw new ShopSphereException("Cart item does not belong to your cart.");
            }

            if (quantity == 0) {
                return cartItemDAO.delete(cartItemId);
            }

            Product product = productDAO.findById(item.getProductId());
            if (product == null || !product.isActive()) {
                throw new ProductNotFoundException("Product not found or inactive.");
            }
            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException("Insufficient stock. Available: " + product.getStockQuantity());
            }

            item.setQuantity(quantity);
            return cartItemDAO.update(item);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error updating cart quantity.", e);
        }
    }

    @Override
    public boolean removeProductFromCart(Long userId, Long cartItemId) {
        try {
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                throw new ShopSphereException("User cart does not exist.");
            }

            CartItem item = cartItemDAO.findById(cartItemId);
            if (item == null || !item.getCartId().equals(cart.getId())) {
                throw new ShopSphereException("Cart item does not belong to your cart.");
            }

            return cartItemDAO.delete(cartItemId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error removing item from cart.", e);
        }
    }

    @Override
    public boolean clearCart(Long userId) {
        try {
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                return false;
            }
            return cartItemDAO.deleteByCartId(cart.getId());
        } catch (SQLException e) {
            throw new ShopSphereException("Database error clearing cart.", e);
        }
    }

    @Override
    public BigDecimal calculateCartSubtotal(Long userId) {
        try {
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                return BigDecimal.ZERO;
            }
            List<CartItem> items = cartItemDAO.findByCartId(cart.getId());
            BigDecimal total = BigDecimal.ZERO;
            for (CartItem item : items) {
                Product product = productDAO.findById(item.getProductId());
                if (product != null && product.isActive()) {
                    total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                }
            }
            return total;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error calculating cart subtotal.", e);
        }
    }
}
