package com.shopsphere.service.impl;

import com.shopsphere.dao.ReviewDAO;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Review;
import com.shopsphere.service.ReviewService;

import java.sql.SQLException;
import java.util.List;

public class ReviewServiceImpl implements ReviewService {

    private final ReviewDAO reviewDAO;

    public ReviewServiceImpl(ReviewDAO reviewDAO) {
        this.reviewDAO = reviewDAO;
    }

    @Override
    public Review addOrUpdateReview(Review review) {
        if (review == null) {
            throw new ShopSphereException("Review details cannot be null.");
        }
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new ShopSphereException("Rating must be between 1 and 5.");
        }

        try {
            // Verify delivery status and purchase eligibility
            boolean hasPurchased = reviewDAO.hasPurchasedProduct(review.getUserId(), review.getProductId());
            if (!hasPurchased) {
                throw new ShopSphereException("Only customers who have purchased the product and had it delivered can review it.");
            }

            Review existing = reviewDAO.findByUserAndProduct(review.getUserId(), review.getProductId());
            if (existing != null) {
                // Update
                existing.setRating(review.getRating());
                existing.setComment(review.getComment());
                reviewDAO.update(existing);
                return existing;
            } else {
                // Create
                return reviewDAO.create(review);
            }
        } catch (SQLException e) {
            throw new ShopSphereException("Database error saving product review.", e);
        }
    }

    @Override
    public List<Review> getReviewsByProduct(Long productId) {
        try {
            return reviewDAO.findByProductId(productId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error fetching product reviews.", e);
        }
    }
}
