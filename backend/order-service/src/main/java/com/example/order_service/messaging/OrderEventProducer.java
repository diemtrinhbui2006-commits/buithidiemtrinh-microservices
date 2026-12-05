package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderPlacedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

	private final RabbitTemplate rabbitTemplate;

	public OrderEventProducer(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

	public void sendOrderPlacedEvent(OrderPlacedEvent event) {
		rabbitTemplate.convertAndSend(
			RabbitMQConfig.ORDER_EXCHANGE,
			RabbitMQConfig.ORDER_ROUTING_KEY,
			event
		);
		System.out.println("[Order Service - Producer] Đã gửi OrderPlacedEvent qua RabbitMQ: " + event);
	}
}
