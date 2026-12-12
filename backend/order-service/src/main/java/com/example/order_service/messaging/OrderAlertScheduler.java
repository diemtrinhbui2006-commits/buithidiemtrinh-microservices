package com.example.order_service.messaging;

import java.time.LocalDateTime;
import java.util.List;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.dto.SystemAlertEvent;
import com.example.order_service.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderAlertScheduler {

	private static final Logger log = LoggerFactory.getLogger(OrderAlertScheduler.class);

	private final OrderService orderService;
	private final RabbitTemplate rabbitTemplate;

	public OrderAlertScheduler(OrderService orderService, RabbitTemplate rabbitTemplate) {
		this.orderService = orderService;
		this.rabbitTemplate = rabbitTemplate;
	}

	@Scheduled(fixedRate = 300000, initialDelay = 30000)
	public void scheduledCheckPendingOrders() {
		try {
			checkAndPublishPendingOrderAlerts();
		} catch (Exception ex) {
			log.warn("Lỗi khi chạy tác vụ định kỳ tổng hợp đơn chưa hoàn tất: {}", ex.getMessage());
		}
	}

	public SystemAlertEvent checkAndPublishPendingOrderAlerts() {
		List<OrderResponseDTO> pendingOrders = orderService.getAllOrderResponses().stream()
			.filter(o -> "PENDING".equalsIgnoreCase(o.getStatus()) || "PREPARING".equalsIgnoreCase(o.getStatus()))
			.toList();

		if (pendingOrders.isEmpty()) {
			return new SystemAlertEvent(
				"order-service",
				"PENDING_ORDERS",
				0,
				"Không có phiếu gọi món nào đang chờ pha chế hoặc chưa thanh toán.",
				LocalDateTime.now()
			);
		}

		String codes = pendingOrders.stream()
			.map(OrderResponseDTO::getOrderCode)
			.reduce((a, b) -> a + ", " + b)
			.orElse("");

		SystemAlertEvent event = new SystemAlertEvent(
			"order-service",
			"PENDING_ORDERS",
			pendingOrders.size(),
			"Tổng hợp " + pendingOrders.size() + " phiếu đang chờ xử lý/thanh toán: " + codes,
			LocalDateTime.now()
		);
		rabbitTemplate.convertAndSend(RabbitMQConfig.ALERT_EXCHANGE, RabbitMQConfig.ALERT_ROUTING_KEY, event);
		log.info("[Order Service - @Scheduled] Đã gửi thông báo tổng hợp đơn qua RabbitMQ: {}", event.message());
		return event;
	}
}
