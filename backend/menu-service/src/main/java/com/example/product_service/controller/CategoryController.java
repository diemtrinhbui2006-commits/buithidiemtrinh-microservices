package com.example.product_service.controller;

import java.util.List;

import com.example.product_service.dto.CategoryRequest;
import com.example.product_service.dto.CategoryResponse;
import com.example.product_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

	private final CategoryService service;

	public CategoryController(CategoryService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<CategoryResponse>> getAll() {
		return ResponseEntity.ok(service.getAllResponses());
	}

	@GetMapping("/search")
	public ResponseEntity<List<CategoryResponse>> searchByName(@RequestParam String name) {
		return ResponseEntity.ok(service.searchResponsesByName(name));
	}

	@GetMapping("/{id}")
	public ResponseEntity<CategoryResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getResponseById(id));
	}

	@PostMapping
	public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromRequest(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
		return ResponseEntity.ok(service.updateFromRequest(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
