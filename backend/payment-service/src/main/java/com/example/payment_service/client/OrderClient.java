package com.example.payment_service.client;

import com.example.payment_service.dto.OrderSummaryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderClient {

	private final RestClient restClient;

	public OrderClient(
		RestClient.Builder builder,
		@Value("${services.order.url}") String orderServiceUrl
	) {
		this.restClient = builder
			.baseUrl(orderServiceUrl)
			.build();
	}

	public OrderSummaryResponse getOrderById(Long orderId) {
		return restClient.get()
			.uri("/api/orders/{id}", orderId)
			.retrieve()
			.body(OrderSummaryResponse.class);
	}
}
