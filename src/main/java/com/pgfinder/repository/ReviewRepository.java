package com.pgfinder.repository;

import com.pgfinder.model.Review;
import com.pgfinder.model.PGProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPgProperty(PGProperty pgProperty);
}
