package com.example.product_service.repository;

import com.example.product_service.entity.ProcessedOrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedOrderEventRepository extends JpaRepository<ProcessedOrderEvent, Long> {
	boolean existsByOrderCode(String orderCode);
}
