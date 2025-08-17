package com.example.springserver.repository;


import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {

    List<Review> findByUser_Id(Long userId);
}
