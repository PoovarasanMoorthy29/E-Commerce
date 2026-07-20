package com.shopsphere.service.impl;

import com.shopsphere.dao.ProductDAO;
import com.shopsphere.dao.WishlistDAO;
import com.shopsphere.exception.ProductNotFoundException;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Product;
import com.shopsphere.model.Wishlist;
import com.shopsphere.service.WishlistService;

import java.sql.SQLException;
import java.util.List;

public class WishlistServiceImpl implements WishlistService {

    private final WishlistDAO wishlistDAO;
    private final ProductDAO productDAO;

    public WishlistServiceImpl(WishlistDAO wishlistDAO, ProductDAO productDAO) {
        this.wishlistDAO = wishlistDAO;
        this.productDAO = productDAO;
    }

    @Override
    public void addProductToWishlist(Long userId, Long productId) {
        try {
            Product product = productDAO.findById(productId);
            if (product == null || !product.isActive()) {
                throw new ProductNotFoundException("Product not found or inactive.");
            }
            if (wishlistDAO.exists(userId, productId)) {
                throw new ShopSphereException("Product is already in your wishlist.");
            }

            Wishlist wishlist = new Wishlist();
            wishlist.setUserId(userId);
            wishlist.setProductId(productId);
            wishlistDAO.create(wishlist);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error adding to wishlist.", e);
        }
    }

    @Override
    public List<Wishlist> getWishlist(Long userId) {
        try {
            return wishlistDAO.findByUserId(userId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error fetching wishlist.", e);
        }
    }

    @Override
    public boolean removeProductFromWishlist(Long userId, Long productId) {
        try {
            return wishlistDAO.delete(userId, productId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error removing from wishlist.", e);
        }
    }
}
