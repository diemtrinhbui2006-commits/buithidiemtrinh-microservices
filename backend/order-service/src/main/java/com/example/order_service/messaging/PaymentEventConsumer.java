package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.PaymentCompletedEvent;
import com.example.order_service.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

	private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

	private final OrderService orderService;

	public PaymentEventConsumer(OrderService orderService) {
		this.orderService = orderService;
	}

	@RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
	public void handlePaymentEvent(PaymentCompletedEvent event) {
		log.info("[Order Service - Consumer] Nhận PaymentCompletedEvent từ RabbitMQ: {}", event);
		if (event == null || event.orderId() == null) {
			throw new AmqpRejectAndDontRequeueException("PaymentCompletedEvent thiếu orderId!");
		}

		String targetStatus = "REFUNDED".equalsIgnoreCase(event.status()) ? "CANCELLED" : "COMPLETED";
		var updated = orderService.updateOrderStatusResponse(event.orderId(), targetStatus);
		log.info("[Order Service - Consumer] Kết quả xử lý đơn {} -> {} ({})",
			event.orderCode(), updated.getStatus(), updated.getMessage());
	}
}
