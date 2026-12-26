/*
package com.phms.service;

import com.phms.pojo.Review;
import com.phms.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> findByUserId(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public Review save(Review review) {
        review.setCreateTime(new Date());
        return reviewRepository.save(review);
    }

    public void deleteById(String id) {
        reviewRepository.deleteById(id);
    }

    public Optional<Review> findById(String id) {
        return reviewRepository.findById(id);
    }
}
*/