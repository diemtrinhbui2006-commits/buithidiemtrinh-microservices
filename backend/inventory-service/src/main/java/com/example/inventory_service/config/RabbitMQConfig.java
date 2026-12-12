package com.example.inventory_service.config;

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

	public static final String ORDER_EXCHANGE = "cafe.order.exchange";
	public static final String INVENTORY_QUEUE = "cafe.inventory.deduct.queue";
	public static final String ORDER_ROUTING_KEY = "cafe.order.placed";

	public static final String ALERT_EXCHANGE = "cafe.alert.exchange";
	public static final String ALERT_QUEUE = "cafe.system.alert.queue";
	public static final String ALERT_ROUTING_KEY = "cafe.alert.notify";

	@Bean
	public DirectExchange cafeOrderExchange() {
		return new DirectExchange(ORDER_EXCHANGE, true, false);
	}

	@Bean
	public Queue inventoryDeductQueue() {
		return new Queue(INVENTORY_QUEUE, true);
	}

	@Bean
	public Binding inventoryDeductBinding(Queue inventoryDeductQueue, DirectExchange cafeOrderExchange) {
		return BindingBuilder.bind(inventoryDeductQueue)
			.to(cafeOrderExchange)
			.with(ORDER_ROUTING_KEY);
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
