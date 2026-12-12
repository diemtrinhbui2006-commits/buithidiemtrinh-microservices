package com.example.inventory_service.messaging;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.OrderPlacedEvent;
import com.example.inventory_service.service.IngredientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryOrderEventConsumer {

	private static final Logger log = LoggerFactory.getLogger(InventoryOrderEventConsumer.class);

	private final IngredientService ingredientService;

	public InventoryOrderEventConsumer(IngredientService ingredientService) {
		this.ingredientService = ingredientService;
	}

	@RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
	public void handleOrderPlaced(OrderPlacedEvent event) {
		log.info("[Inventory Service - Consumer] Nhận OrderPlacedEvent từ RabbitMQ: {}", event);
		try {
			ingredientService.processOrderPlaced(event);
		} catch (IllegalArgumentException ex) {
			log.warn("[Inventory Service - Consumer] Dữ liệu Message không hợp lệ: {}", ex.getMessage());
			throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
		}
	}
}
