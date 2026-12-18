package com.example.payment_service.repository;

import java.util.List;

import com.example.payment_service.entity.LoyaltyEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoyaltyEntryRepository extends JpaRepository<LoyaltyEntry, Long> {
	List<LoyaltyEntry> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
	List<LoyaltyEntry> findTop50ByOrderByCreatedAtDesc();
}
