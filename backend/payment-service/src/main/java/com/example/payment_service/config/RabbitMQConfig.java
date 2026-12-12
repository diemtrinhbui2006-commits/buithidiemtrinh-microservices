package com.example.payment_service.config;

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

	public static final String PAYMENT_EXCHANGE = "cafe.payment.exchange";
	public static final String PAYMENT_QUEUE = "cafe.order.payment.queue";
	public static final String PAYMENT_ROUTING_KEY = "cafe.payment.completed";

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
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}
