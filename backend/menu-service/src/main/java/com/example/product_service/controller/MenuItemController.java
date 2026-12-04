package com.example.product_service.controller;

import java.util.List;

import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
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
	public ResponseEntity<MenuItem> create(@Valid @RequestBody MenuItem menuItem) {
		MenuItem created = service.create(menuItem);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<MenuItem> update(@PathVariable Long id, @Valid @RequestBody MenuItem menuItem) {
		return service.update(id, menuItem)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		if (service.delete(id)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

	@GetMapping("/search")
	public ResponseEntity<List<MenuItem>> searchByName(@RequestParam String name) {
		return ResponseEntity.ok(service.searchByName(name));
	}

	@GetMapping("/category/{categoryId}")
	public ResponseEntity<List<MenuItem>> getByCategory(@PathVariable Long categoryId) {
		return ResponseEntity.ok(service.getByCategory(categoryId));
	}
}
