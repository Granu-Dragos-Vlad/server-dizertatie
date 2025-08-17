package com.example.springserver.service;

import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Review;
import com.example.springserver.repository.entity.ReviewDTO;

import java.util.List;

public interface ReviewService {

    void addReview(Long userId, Long clinicId, Double rating, String comment);

    Boolean deleteReview(Long id);

    List<Review> getAllReviews();

    Review getReviewById(Long id);

    List<Review> getReviewsbyUID(Long uid);

    boolean updateReview(Long uid, ReviewDTO reviewDTO);
}
