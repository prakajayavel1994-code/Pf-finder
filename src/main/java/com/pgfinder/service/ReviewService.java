package com.pgfinder.service;

import com.pgfinder.model.Review;
import com.pgfinder.model.PGProperty;
import com.pgfinder.model.User;

import java.util.List;

public interface ReviewService {
    Review addReview(int rating, String comment, User student, PGProperty pgProperty);
    List<Review> getReviewsForProperty(PGProperty pgProperty);
}
