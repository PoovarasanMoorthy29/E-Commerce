package com.shopsphere.service;

import com.shopsphere.model.Review;
import java.util.List;

public interface ReviewService {
    Review addOrUpdateReview(Review review);
    List<Review> getReviewsByProduct(Long productId);
}
