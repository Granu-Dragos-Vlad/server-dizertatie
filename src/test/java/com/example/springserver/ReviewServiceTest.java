package com.example.springserver;

import com.example.springserver.exception.ReviewNotFoundException;
import com.example.springserver.repository.ReviewRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.entity.*;
import com.example.springserver.service.implementation.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClinicRepository clinicRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;
    private User user;
    private Clinic clinic;

    @BeforeEach
    void setup() {
        user = new User("john", "john@example.com", "pass123");
        user.setId(1L);
        clinic = new Clinic();
        clinic.setId(1L);
        review = new Review();
        review.setId(1L);
        review.setUser(user);
        review.setClinic(clinic);
        review.setComment("Good");
        review.setRating(4.0);
    }

    @Test
    void addReview_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        reviewService.addReview(1L, 1L, 4.0, "Great clinic");

        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void addReview_userOrClinicNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        assertThrows(ReviewNotFoundException.class, () ->
                reviewService.addReview(1L, 1L, 4.0, "Test comment"));
    }

    @Test
    void deleteReview_success() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));

        boolean result = reviewService.deleteReview(1L);

        assertTrue(result);
        verify(reviewRepository).delete(review);
    }

    @Test
    void deleteReview_notFound_throwsException() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class, () ->
                reviewService.deleteReview(1L));
    }

    @Test
    void getAllReviews_success() {
        when(reviewRepository.findAll()).thenReturn(List.of(review));

        List<Review> result = reviewService.getAllReviews();

        assertEquals(1, result.size());
        assertEquals("Good", result.get(0).getComment());
    }

    @Test
    void getReviewById_success() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));

        Review result = reviewService.getReviewById(1L);

        assertEquals("Good", result.getComment());
    }

    @Test
    void getReviewById_notFound_throwsException() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class, () ->
                reviewService.getReviewById(1L));
    }

    @Test
    void getReviewsByUID_returnsList() {
        when(reviewRepository.findByUser_Id(1L)).thenReturn(List.of(review));

        List<Review> result = reviewService.getReviewsbyUID(1L);

        assertEquals(1, result.size());
    }

    @Test
    void updateReview_success() {
        ReviewDTO dto = new ReviewDTO();
        dto.setComment("Updated comment");
        dto.setRating(5.0);

        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));

        boolean result = reviewService.updateReview(1L, dto);

        assertTrue(result);
        assertEquals("Updated comment", review.getComment());
        assertEquals(5.0, review.getRating());
        verify(reviewRepository).save(review);
    }

    @Test
    void updateReview_notFound_returnsFalse() {
        ReviewDTO dto = new ReviewDTO();
        dto.setComment("No update");
        dto.setRating(2.0);

        when(reviewRepository.findById(99L)).thenReturn(Optional.empty());

        boolean result = reviewService.updateReview(99L, dto);

        assertFalse(result);
    }
}

