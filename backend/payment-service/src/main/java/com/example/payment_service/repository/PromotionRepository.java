package com.example.payment_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.payment_service.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
	Optional<Promotion> findByCodeIgnoreCase(String code);
	List<Promotion> findAllByOrderByIdDesc();
}
