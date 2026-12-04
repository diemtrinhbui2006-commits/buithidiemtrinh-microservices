package com.example.order_service.client;

import com.example.order_service.dto.MenuItemResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MenuClient {

	private final RestClient restClient;

	public MenuClient(
		RestClient.Builder builder,
		@Value("${services.menu.url}") String url
	) {
		this.restClient = builder
			.baseUrl(url)
			.build();
	}

	public MenuItemResponse getById(Long id) {
		return restClient.get()
			.uri("/api/menu-items/{id}", id)
			.retrieve()
			.body(MenuItemResponse.class);
	}
}
