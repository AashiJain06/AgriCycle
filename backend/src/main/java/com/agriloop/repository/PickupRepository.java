package com.agriloop.repository;

import com.agriloop.model.Pickup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PickupRepository extends JpaRepository<Pickup, Long> {
    Optional<Pickup> findByRequestId(Long requestId);
}
