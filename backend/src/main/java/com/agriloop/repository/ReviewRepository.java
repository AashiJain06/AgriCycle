package com.agriloop.repository;

import com.agriloop.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByRequestIdAndReviewerId(Long requestId, Long reviewerId);

    @Query("select avg(r.rating) from Review r where r.reviewee.id = :id")
    Double averageFor(@Param("id") Long id);
}
