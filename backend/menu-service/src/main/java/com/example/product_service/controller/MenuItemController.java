package com.example.product_service.controller;

import java.util.List;

import com.example.product_service.dto.MenuItemRequest;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

	private final MenuItemService service;

	public MenuItemController(MenuItemService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<MenuItemResponse>> getAll() {
		return ResponseEntity.ok(service.getAllResponses());
	}

	@GetMapping("/{id}")
	public ResponseEntity<MenuItemResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getResponseById(id));
	}

	@PostMapping
	public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromRequest(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<MenuItemResponse> update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
		return ResponseEntity.ok(service.updateFromRequest(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	public ResponseEntity<List<MenuItemResponse>> searchByName(@RequestParam String name) {
		return ResponseEntity.ok(service.searchResponsesByName(name));
	}

	@GetMapping("/category/{categoryId}")
	public ResponseEntity<List<MenuItemResponse>> getByCategory(@PathVariable Long categoryId) {
		return ResponseEntity.ok(service.getResponsesByCategory(categoryId));
	}
}
