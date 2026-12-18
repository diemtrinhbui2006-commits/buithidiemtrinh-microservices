package com.example.inventory_service.messaging;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.IngredientResponse;
import com.example.inventory_service.dto.SystemAlertEvent;
import com.example.inventory_service.service.IngredientService;

@Component
public class InventoryAlertScheduler {

	private static final Logger log = LoggerFactory.getLogger(InventoryAlertScheduler.class);

	private final IngredientService ingredientService;
	private final RabbitTemplate rabbitTemplate;

	public InventoryAlertScheduler(IngredientService ingredientService, RabbitTemplate rabbitTemplate) {
		this.ingredientService = ingredientService;
		this.rabbitTemplate = rabbitTemplate;
	}
	
	@Scheduled(fixedRate = 300000, initialDelay = 20000)
	public void scheduledCheckLowStockIngredients() {
		try {
			checkAndPublishLowStockAlerts();
		} catch (Exception ex) {
			log.warn("Lỗi khi chạy tác vụ định kỳ cảnh báo nguyên liệu: {}", ex.getMessage());
		}
	}

	public SystemAlertEvent checkAndPublishLowStockAlerts() {
		List<IngredientResponse> lowItems = ingredientService.getLowStockIngredients();
		if (lowItems.isEmpty()) {
			return new SystemAlertEvent(
				"inventory-service",
				"LOW_INGREDIENT",
				0,
				"Tất cả nguyên liệu trong kho đều đạt ngưỡng an toàn.",
				LocalDateTime.now()
			);
		}

		String names = lowItems.stream()
			.map(i -> i.name() + " (" + i.currentStock() + " " + i.unit() + ")")
			.reduce((a, b) -> a + ", " + b)
			.orElse("");

		SystemAlertEvent event = new SystemAlertEvent(
			"inventory-service",
			"LOW_INGREDIENT",
			lowItems.size(),
			"Cảnh báo nguyên liệu sắp hết: " + names,
			LocalDateTime.now()
		);
		rabbitTemplate.convertAndSend(RabbitMQConfig.ALERT_EXCHANGE, RabbitMQConfig.ALERT_ROUTING_KEY, event);
		log.info("[Inventory Service - @Scheduled] Đã gửi cảnh báo kho qua RabbitMQ: {}", event.message());
		return event;
	}
}
