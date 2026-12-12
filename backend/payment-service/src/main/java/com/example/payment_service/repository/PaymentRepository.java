package com.example.payment_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
	Optional<Payment> findByOrderId(Long orderId);
	boolean existsByOrderIdAndStatus(Long orderId, String status);
	List<Payment> findByStatusOrderByCreatedAtDesc(String status);
	List<Payment> findByOrderByCreatedAtDesc();
}
