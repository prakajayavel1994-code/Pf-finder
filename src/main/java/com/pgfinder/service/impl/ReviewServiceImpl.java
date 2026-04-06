package com.pgfinder.service.impl;

import com.pgfinder.model.PGProperty;
import com.pgfinder.model.Review;
import com.pgfinder.model.User;
import com.pgfinder.repository.ReviewRepository;
import com.pgfinder.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository repo;

    public ReviewServiceImpl(ReviewRepository repo) {
        this.repo = repo;
    }

    @Override
    public Review addReview(int rating, String comment, User student, PGProperty pgProperty) {
        Review review = new Review(rating, comment, student, pgProperty);
        return repo.save(review);
    }

    @Override
    public List<Review> getReviewsForProperty(PGProperty pgProperty) {
        return repo.findByPgProperty(pgProperty);
    }
}
