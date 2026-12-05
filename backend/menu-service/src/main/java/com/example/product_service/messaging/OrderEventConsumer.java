package com.example.product_service.messaging;

import com.example.product_service.config.RabbitMQConfig;
import com.example.product_service.dto.OrderPlacedEvent;
import com.example.product_service.service.MenuItemService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

	private final MenuItemService menuItemService;

	public OrderEventConsumer(MenuItemService menuItemService) {
		this.menuItemService = menuItemService;
	}

	@RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
	public void handleOrderPlaced(OrderPlacedEvent event) {
		System.out.println("====================================================");
		System.out.println("[Menu Service - Consumer] Nhận Event từ RabbitMQ: " + event);
		System.out.println("Consumer Thread: " + Thread.currentThread().getName());

		try {
			menuItemService.processOrderPlaced(event);
			System.out.println("[Menu Service - Consumer] Xử lý cập nhật thực đơn thành công cho đơn: " + event.orderCode());
		} catch (IllegalArgumentException ex) {
			System.err.println("❌ [Menu Service - Consumer] Dữ liệu Message không hợp lệ: " + ex.getMessage());
			throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
		}
		System.out.println("====================================================");
	}
}
