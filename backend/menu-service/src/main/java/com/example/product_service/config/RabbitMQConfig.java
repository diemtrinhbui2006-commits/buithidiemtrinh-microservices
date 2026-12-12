package com.example.product_service.config;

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
	public static final String ORDER_QUEUE = "cafe.menu.stock.queue";
	public static final String ORDER_ROUTING_KEY = "cafe.order.placed";

	public static final String ALERT_EXCHANGE = "cafe.alert.exchange";
	public static final String ALERT_QUEUE = "cafe.system.alert.queue";
	public static final String ALERT_ROUTING_KEY = "cafe.alert.notify";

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
