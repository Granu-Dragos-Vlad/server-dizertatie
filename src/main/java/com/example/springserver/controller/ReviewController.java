package com.example.springserver.controller;


import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Review;
import com.example.springserver.repository.entity.ReviewDTO;
import com.example.springserver.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<String> addReview(@RequestBody ReviewDTO reviewRequest) {
        try {
            reviewService.addReview(
                    reviewRequest.getUserId(),
                    reviewRequest.getClinicId(),
                    reviewRequest.getRating(),
                    reviewRequest.getComment()
            );
            return new ResponseEntity<>("Review added successfully.", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            return new ResponseEntity<>("Review deleted successfully.", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.getAllReviews();
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        try {
            Review review = reviewService.getReviewById(id);
            return new ResponseEntity<>(review, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/user/{uid}")
    public ResponseEntity<List<Review>> getReviewsByUserId(@PathVariable Long uid) {
        List<Review> reviews = reviewService.getReviewsbyUID(uid);

        if (reviews.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(reviews);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateReview(@PathVariable Long id, @RequestBody ReviewDTO reviewDTO) {
        try {
            boolean isUpdated = reviewService.updateReview(id, reviewDTO);

            if (isUpdated) {
                return ResponseEntity.ok("Review updated successfully.");
            } else {
                return ResponseEntity.status(404).body("Review not found.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error updating review: " + e.getMessage());
        }
    }

}

