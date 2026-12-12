package com.example.product_service.messaging;

import java.time.LocalDateTime;
import java.util.List;

import com.example.product_service.config.RabbitMQConfig;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.dto.SystemAlertEvent;
import com.example.product_service.service.MenuItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MenuAlertScheduler {

	private static final Logger log = LoggerFactory.getLogger(MenuAlertScheduler.class);
	private static final int LOW_MENU_STOCK_THRESHOLD = 5;

	private final MenuItemService menuItemService;
	private final RabbitTemplate rabbitTemplate;

	public MenuAlertScheduler(MenuItemService menuItemService, RabbitTemplate rabbitTemplate) {
		this.menuItemService = menuItemService;
		this.rabbitTemplate = rabbitTemplate;
	}

	@Scheduled(fixedRate = 300000, initialDelay = 25000)
	public void scheduledCheckLowStockMenuItems() {
		try {
			checkAndPublishLowStockAlerts();
		} catch (Exception ex) {
			log.warn("Lỗi khi chạy tác vụ định kỳ cảnh báo món sắp hết: {}", ex.getMessage());
		}
	}

	public SystemAlertEvent checkAndPublishLowStockAlerts() {
		List<MenuItemResponse> lowItems = menuItemService.getAllResponses().stream()
			.filter(item -> Boolean.FALSE.equals(item.isAvailable())
				|| (item.stockQuantity() != null && item.stockQuantity() <= LOW_MENU_STOCK_THRESHOLD))
			.toList();

		if (lowItems.isEmpty()) {
			return new SystemAlertEvent(
				"menu-service",
				"LOW_MENU_STOCK",
				0,
				"Tất cả món nước trên thực đơn đều còn đủ số lượng.",
				LocalDateTime.now()
			);
		}

		String names = lowItems.stream()
			.map(i -> i.name() + " (còn " + i.stockQuantity() + ")")
			.reduce((a, b) -> a + ", " + b)
			.orElse("");

		SystemAlertEvent event = new SystemAlertEvent(
			"menu-service",
			"LOW_MENU_STOCK",
			lowItems.size(),
			"Cảnh báo món sắp hết / ngưng bán: " + names,
			LocalDateTime.now()
		);
		rabbitTemplate.convertAndSend(RabbitMQConfig.ALERT_EXCHANGE, RabbitMQConfig.ALERT_ROUTING_KEY, event);
		log.info("[Menu Service - @Scheduled] Đã gửi cảnh báo thực đơn qua RabbitMQ: {}", event.message());
		return event;
	}
}
