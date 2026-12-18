package com.example.order_service.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.example.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByOrderByCreatedAtDesc();
	List<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

	@Query("""
		SELECT o FROM Order o
		WHERE (:status IS NULL OR :status = '' OR UPPER(o.status) = UPPER(:status))
		  AND (:orderType IS NULL OR :orderType = '' OR UPPER(o.orderType) = UPPER(:orderType))
		  AND (:keyword IS NULL OR :keyword = ''
		       OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
		       OR LOWER(COALESCE(o.customerName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
	""")
	Page<Order> filterOrders(
		@Param("status") String status,
		@Param("orderType") String orderType,
		@Param("keyword") String keyword,
		Pageable pageable
	);
}
