package com.example.inventory_service.controller;

import java.util.List;

import com.example.inventory_service.dto.DrinkRecipeDto.*;
import com.example.inventory_service.service.DrinkRecipeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
public class DrinkRecipeController {

	private final DrinkRecipeService recipeService;

	public DrinkRecipeController(DrinkRecipeService recipeService) {
		this.recipeService = recipeService;
	}

	@GetMapping
	public ResponseEntity<List<DrinkRecipeResponse>> getAll(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) String size,
		@RequestParam(required = false) String group
	) {
		return ResponseEntity.ok(recipeService.getAll(q, size, group));
	}

	@GetMapping("/groups")
	public ResponseEntity<List<String>> getGroups() {
		return ResponseEntity.ok(recipeService.getCategoryGroups());
	}

	@GetMapping("/preview")
	public ResponseEntity<RecipePreviewResponse> preview(
		@RequestParam(required = false) Long recipeId,
		@RequestParam(required = false) String drinkName,
		@RequestParam(required = false) String size,
		@RequestParam(required = false) String sugarLevel,
		@RequestParam(defaultValue = "1") Integer quantity
	) {
		return ResponseEntity.ok(recipeService.preview(recipeId, drinkName, size, sugarLevel, quantity));
	}

	@GetMapping("/{id}")
	public ResponseEntity<DrinkRecipeResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(recipeService.getById(id));
	}

	@PostMapping
	public ResponseEntity<DrinkRecipeResponse> create(@Valid @RequestBody DrinkRecipeRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.create(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<DrinkRecipeResponse> update(
		@PathVariable Long id,
		@Valid @RequestBody DrinkRecipeRequest request
	) {
		return ResponseEntity.ok(recipeService.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		recipeService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
