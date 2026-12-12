package com.example.product_service.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "processed_order_events")
public class ProcessedOrderEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_code", nullable = false, unique = true, length = 60)
	private String orderCode;

	@Column(name = "processed_at", nullable = false)
	private LocalDateTime processedAt = LocalDateTime.now();

	public ProcessedOrderEvent() {
	}

	public ProcessedOrderEvent(String orderCode) {
		this.orderCode = orderCode;
		this.processedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public LocalDateTime getProcessedAt() {
		return processedAt;
	}
}
