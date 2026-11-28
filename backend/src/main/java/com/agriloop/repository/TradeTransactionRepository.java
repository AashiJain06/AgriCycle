package com.agriloop.repository;

import com.agriloop.model.TradeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeTransactionRepository extends JpaRepository<TradeTransaction, Long> {
    List<TradeTransaction> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
    List<TradeTransaction> findByIndustryIdOrderByCreatedAtDesc(Long industryId);
    List<TradeTransaction> findAllByOrderByCreatedAtDesc();
}
