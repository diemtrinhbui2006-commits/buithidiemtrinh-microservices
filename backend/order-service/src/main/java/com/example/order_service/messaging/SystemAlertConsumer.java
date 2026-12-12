package com.example.order_service.messaging;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.SystemAlertEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SystemAlertConsumer {

	private static final Logger log = LoggerFactory.getLogger(SystemAlertConsumer.class);
	private static final int MAX_RECENT_ALERTS = 50;

	private final Deque<SystemAlertEvent> recentAlerts = new ConcurrentLinkedDeque<>();

	@RabbitListener(queues = RabbitMQConfig.ALERT_QUEUE)
	public void receiveSystemAlert(SystemAlertEvent event) {
		if (event == null) {
			return;
		}
		log.info("[System Alert - Consumer] [{} | {}] {}",
			event.sourceService(), event.alertType(), event.message());
		recentAlerts.addFirst(event);
		while (recentAlerts.size() > MAX_RECENT_ALERTS) {
			recentAlerts.removeLast();
		}
	}

	public List<SystemAlertEvent> getRecentAlerts() {
		return new ArrayList<>(recentAlerts);
	}
}
