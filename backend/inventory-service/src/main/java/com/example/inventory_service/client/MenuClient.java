package com.example.inventory_service.client;

import java.util.List;

import com.example.inventory_service.dto.MenuItemSummaryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MenuClient {

	private final RestClient restClient;

	public MenuClient(
		RestClient.Builder builder,
		@Value("${services.menu.url}") String menuServiceUrl
	) {
		this.restClient = builder
			.baseUrl(menuServiceUrl)
			.build();
	}

	public MenuItemSummaryResponse getMenuItemById(Long menuItemId) {
		return restClient.get()
			.uri("/api/menu-items/{id}", menuItemId)
			.retrieve()
			.body(MenuItemSummaryResponse.class);
	}

	public List<MenuItemSummaryResponse> getAllMenuItemsSafe() {
		try {
			List<MenuItemSummaryResponse> items = restClient.get()
				.uri("/api/menu-items")
				.retrieve()
				.body(new ParameterizedTypeReference<List<MenuItemSummaryResponse>>() {});
			return items != null ? items : List.of();
		} catch (Exception ex) {
			return List.of();
		}
	}
}
