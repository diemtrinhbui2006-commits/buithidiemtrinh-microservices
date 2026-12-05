package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.EmailMessageDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmailProducer {

	private final RabbitTemplate rabbitTemplate;

	public EmailProducer(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

	// Gui Message dang String (Muc 6)
	public void sendMessage(String message) {
		rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, message);
		System.out.println("Producer - Đã gửi Message (String): " + message);
	}

	// Gui Message dang JSON DTO (Muc 14)
	public void sendJsonMessage(EmailMessageDTO emailMessage) {
		rabbitTemplate.convertAndSend(RabbitMQConfig.JSON_QUEUE_NAME, emailMessage);
		System.out.println("Producer - Đã gửi Message (JSON): " + emailMessage);
	}
}
