package com.example.springserver.service.implementation;

import com.example.springserver.exception.ReviewNotFoundException;
import com.example.springserver.repository.ReviewRepository;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.*;
import com.example.springserver.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository, UserRepository userRepository, ClinicRepository clinicRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
    }

    @Override
    public void addReview(Long userId, Long clinicId, Double rating, String comment) {
        Optional<User> user = userRepository.findById(userId);
        Optional<Clinic> clinic = clinicRepository.findById(clinicId);

        if (user.isPresent() && clinic.isPresent()) {
            Review review = new Review();
            review.setUser(user.get());
            review.setClinic(clinic.get());
            review.setRating(rating);
            review.setComment(comment);
            reviewRepository.save(review);
        } else {
            throw new ReviewNotFoundException("User or Clinic not found.");
        }
    }

    @Override
    public Boolean deleteReview(Long id) {
        Optional<Review> review = reviewRepository.findById(id);
        if (review.isPresent()) {
            reviewRepository.delete(review.get());
        } else {
            throw new ReviewNotFoundException("Review not found with id " + id);
        }
        return true;
    }

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public Review getReviewById(Long id) {
        Optional<Review> review = reviewRepository.findById(id);
        if (review.isPresent()) {
            return review.get();
        } else {
            throw new ReviewNotFoundException("Review not found with id " + id);
        }
    }

    @Override
    public List<Review> getReviewsbyUID(Long uid)
    {
        return reviewRepository.findByUser_Id(uid);
    }
    @Override
    public boolean updateReview(Long id, ReviewDTO reviewDTO) {

        Review existingReview = reviewRepository.findById(id).orElse(null);

        if (existingReview == null) {
            return false;
        }
        existingReview.setComment(reviewDTO.getComment());
        existingReview.setRating(reviewDTO.getRating());


        reviewRepository.save(existingReview);


        return true;
    }
}
