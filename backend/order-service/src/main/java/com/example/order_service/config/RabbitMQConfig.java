package com.example.order_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

	public static final String QUEUE_NAME = "email.queue";
	public static final String JSON_QUEUE_NAME = "email.json.queue";

	@Bean
	public Queue emailQueue() {
		return new Queue(QUEUE_NAME, true);
	}

	@Bean
	public Queue emailJsonQueue() {
		return new Queue(JSON_QUEUE_NAME, true);
	}

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}
