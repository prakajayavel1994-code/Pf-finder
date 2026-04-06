package com.pgfinder.controller;

import com.pgfinder.dto.ReviewDto;
import com.pgfinder.model.PGProperty;
import com.pgfinder.model.Review;
import com.pgfinder.model.User;
import com.pgfinder.repository.PGPropertyRepository;
import com.pgfinder.repository.UserRepository;
import com.pgfinder.security.UserPrincipal;
import com.pgfinder.service.PGPropertyService;
import com.pgfinder.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewService reviewService;
    private final PGPropertyService pgPropertyService;
    private final UserRepository userRepository;

    public ReviewController(ReviewService reviewService, PGPropertyService pgPropertyService, UserRepository userRepository) {
        this.reviewService = reviewService;
        this.pgPropertyService = pgPropertyService;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    @PostMapping
    public ResponseEntity<ReviewDto> addReview(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody ReviewDto dto) {
        User student = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        PGProperty pgProperty = pgPropertyService.getById(dto.getPgId());

        Review saved = reviewService.addReview(dto.getRating(), dto.getComment(), student, pgProperty);
        dto.setId(saved.getId());
        dto.setStudentId(student.getId());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/pg/{pgId}")
    public ResponseEntity<List<ReviewDto>> getReviews(@PathVariable Long pgId) {
        PGProperty pgProperty = pgPropertyService.getById(pgId);
        List<ReviewDto> list = reviewService.getReviewsForProperty(pgProperty).stream().map(r -> {
            ReviewDto out = new ReviewDto();
            out.setId(r.getId());
            out.setRating(r.getRating());
            out.setComment(r.getComment());
            out.setStudentId(r.getStudent().getId());
            out.setPgId(r.getPgProperty().getId());
            return out;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }
}
