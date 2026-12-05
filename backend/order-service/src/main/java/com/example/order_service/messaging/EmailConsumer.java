package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.EmailMessageDTO;
import com.example.order_service.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer {

	private final EmailService emailService;

	public EmailConsumer(EmailService emailService) {
		this.emailService = emailService;
	}

	// Nhan Message dang String (Muc 7)
	@RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
	public void receiveMessage(String message) throws InterruptedException {
		System.out.println("Consumer - Nhận Message (String): " + message);
		System.out.println("Consumer Thread: " + Thread.currentThread().getName());
		emailService.sendEmail();
	}

	// Nhan Message dang JSON DTO (Muc 14)
	@RabbitListener(queues = RabbitMQConfig.JSON_QUEUE_NAME)
	public void receiveJsonMessage(EmailMessageDTO emailMessage) throws InterruptedException {
		System.out.println("Consumer - Nhận Message (JSON): "
			+ "Đơn=" + emailMessage.orderCode()
			+ ", Khách=" + emailMessage.customerName()
			+ ", Email=" + emailMessage.customerEmail()
			+ ", Tổng=" + emailMessage.totalAmount());
		System.out.println("Consumer Thread: " + Thread.currentThread().getName());
		emailService.sendEmail();
	}
}
