package com.agriloop.repository;

import com.agriloop.model.PurchaseRequest;
import com.agriloop.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RequestRepository extends JpaRepository<PurchaseRequest, Long> {
    List<PurchaseRequest> findByListingFarmerIdOrderByCreatedAtDesc(Long farmerId);
    List<PurchaseRequest> findByIndustryIdOrderByCreatedAtDesc(Long industryId);
    List<PurchaseRequest> findAllByOrderByCreatedAtDesc();
    boolean existsByListingIdAndIndustryIdAndStatusIn(Long listingId, Long industryId, Collection<RequestStatus> statuses);
    long countByListingFarmerIdAndStatusIn(Long farmerId, Collection<RequestStatus> statuses);
    long countByIndustryIdAndStatusIn(Long industryId, Collection<RequestStatus> statuses);
}
