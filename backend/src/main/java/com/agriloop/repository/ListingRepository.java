package com.agriloop.repository;

import com.agriloop.model.Listing;
import com.agriloop.model.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findByStatusOrderByCreatedAtDesc(ListingStatus status);
    List<Listing> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
    List<Listing> findAllByOrderByCreatedAtDesc();
    long countByFarmerIdAndStatus(Long farmerId, ListingStatus status);
    long countByStatus(ListingStatus status);
}
