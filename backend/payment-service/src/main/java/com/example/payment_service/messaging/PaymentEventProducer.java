package com.example.payment_service.messaging;

import com.example.payment_service.config.RabbitMQConfig;
import com.example.payment_service.dto.PaymentCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

	private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);

	private final RabbitTemplate rabbitTemplate;

	public PaymentEventProducer(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

	public void sendPaymentCompletedEvent(PaymentCompletedEvent event) {
		rabbitTemplate.convertAndSend(
			RabbitMQConfig.PAYMENT_EXCHANGE,
			RabbitMQConfig.PAYMENT_ROUTING_KEY,
			event
		);
		log.info("[Payment Service - Producer] Đã gửi PaymentCompletedEvent qua RabbitMQ: {}", event);
	}
}
