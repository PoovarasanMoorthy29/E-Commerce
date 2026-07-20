package com.shopsphere.service;

import com.shopsphere.model.Wishlist;
import java.util.List;

public interface WishlistService {
    void addProductToWishlist(Long userId, Long productId);
    List<Wishlist> getWishlist(Long userId);
    boolean removeProductFromWishlist(Long userId, Long productId);
}
