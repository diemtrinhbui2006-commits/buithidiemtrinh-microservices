package com.example.product_service.controller;

import java.util.List;

import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.service.MenuItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/products")
public class ProductCompatibilityController {

	private final MenuItemService menuItemService;

	public ProductCompatibilityController(MenuItemService menuItemService) {
		this.menuItemService = menuItemService;
	}

	@GetMapping
	public ResponseEntity<List<MenuItemResponse>> getAllProducts() {
		return ResponseEntity.ok(menuItemService.getAllResponses());
	}

	@GetMapping("/{id}")
	public ResponseEntity<MenuItemResponse> getProductById(@PathVariable Long id) {
		return ResponseEntity.ok(menuItemService.getResponseById(id));
	}
}
