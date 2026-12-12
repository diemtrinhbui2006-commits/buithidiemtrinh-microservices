package com.example.payment_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.payment_service.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
	Optional<Payment> findByOrderId(Long orderId);
	boolean existsByOrderIdAndStatus(Long orderId, String status);
	List<Payment> findByStatusOrderByCreatedAtDesc(String status);
	List<Payment> findByOrderByCreatedAtDesc();

	@Query("""
		SELECT p FROM Payment p
		WHERE (:status IS NULL OR :status = '' OR UPPER(p.status) = UPPER(:status))
		  AND (:method IS NULL OR :method = '' OR UPPER(p.paymentMethod) = UPPER(:method))
		  AND (:keyword IS NULL OR :keyword = ''
		       OR LOWER(p.paymentCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
		       OR LOWER(p.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')))
	""")
	Page<Payment> filterPayments(
		@Param("status") String status,
		@Param("method") String method,
		@Param("keyword") String keyword,
		Pageable pageable
	);
}
