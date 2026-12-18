package com.example.payment_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.payment_service.entity.LoyaltyReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoyaltyRewardRepository extends JpaRepository<LoyaltyReward, Long> {
	Optional<LoyaltyReward> findByCodeIgnoreCase(String code);
	List<LoyaltyReward> findAllByOrderByPointsRequiredAsc();
}
