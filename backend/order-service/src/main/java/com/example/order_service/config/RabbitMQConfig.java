package com.example.order_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

	// Cau C: Demo Email Queue
	public static final String QUEUE_NAME = "email.queue";
	public static final String JSON_QUEUE_NAME = "email.json.queue";

	// Cau D: Nghiep vu Quan nuoc - Giao tiep bat dong bo Order Service -> Menu Service & Inventory Service
	public static final String ORDER_EXCHANGE = "cafe.order.exchange";
	public static final String ORDER_QUEUE = "cafe.menu.stock.queue";
	public static final String ORDER_ROUTING_KEY = "cafe.order.placed";

	// Lab 05: Nghiep vu Thanh toan - Giao tiep bat dong bo Payment Service -> Order Service
	public static final String PAYMENT_EXCHANGE = "cafe.payment.exchange";
	public static final String PAYMENT_QUEUE = "cafe.order.payment.queue";
	public static final String PAYMENT_ROUTING_KEY = "cafe.payment.completed";

	// Lab 05 Cau C.4: Kenh canh bao / thong bao tu dong (@Scheduled + RabbitMQ)
	public static final String ALERT_EXCHANGE = "cafe.alert.exchange";
	public static final String ALERT_QUEUE = "cafe.system.alert.queue";
	public static final String ALERT_ROUTING_KEY = "cafe.alert.notify";

	@Bean
	public Queue emailQueue() {
		return new Queue(QUEUE_NAME, true);
	}

	@Bean
	public Queue emailJsonQueue() {
		return new Queue(JSON_QUEUE_NAME, true);
	}

	@Bean
	public DirectExchange cafeOrderExchange() {
		return new DirectExchange(ORDER_EXCHANGE, true, false);
	}

	@Bean
	public Queue menuStockQueue() {
		return new Queue(ORDER_QUEUE, true);
	}

	@Bean
	public Binding menuStockBinding(Queue menuStockQueue, DirectExchange cafeOrderExchange) {
		return BindingBuilder.bind(menuStockQueue)
			.to(cafeOrderExchange)
			.with(ORDER_ROUTING_KEY);
	}

	@Bean
	public DirectExchange cafePaymentExchange() {
		return new DirectExchange(PAYMENT_EXCHANGE, true, false);
	}

	@Bean
	public Queue orderPaymentQueue() {
		return new Queue(PAYMENT_QUEUE, true);
	}

	@Bean
	public Binding orderPaymentBinding(Queue orderPaymentQueue, DirectExchange cafePaymentExchange) {
		return BindingBuilder.bind(orderPaymentQueue)
			.to(cafePaymentExchange)
			.with(PAYMENT_ROUTING_KEY);
	}

	@Bean
	public DirectExchange cafeAlertExchange() {
		return new DirectExchange(ALERT_EXCHANGE, true, false);
	}

	@Bean
	public Queue systemAlertQueue() {
		return new Queue(ALERT_QUEUE, true);
	}

	@Bean
	public Binding systemAlertBinding(Queue systemAlertQueue, DirectExchange cafeAlertExchange) {
		return BindingBuilder.bind(systemAlertQueue)
			.to(cafeAlertExchange)
			.with(ALERT_ROUTING_KEY);
	}

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}
