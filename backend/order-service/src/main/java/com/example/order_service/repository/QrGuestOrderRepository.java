package com.example.order_service.repository;

import java.util.List;

import com.example.order_service.entity.QrGuestOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QrGuestOrderRepository extends JpaRepository<QrGuestOrder, Long> {
	List<QrGuestOrder> findAllByOrderByCreatedAtDesc();
	List<QrGuestOrder> findByStatusOrderByCreatedAtDesc(String status);
}
