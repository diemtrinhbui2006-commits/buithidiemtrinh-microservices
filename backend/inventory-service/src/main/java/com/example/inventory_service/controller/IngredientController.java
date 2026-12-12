package com.example.inventory_service.controller;

import java.util.List;

import com.example.inventory_service.dto.IngredientRequest;
import com.example.inventory_service.dto.IngredientResponse;
import com.example.inventory_service.dto.InventoryTransactionResponse;
import com.example.inventory_service.dto.MenuItemSummaryResponse;
import com.example.inventory_service.dto.StockMovementRequest;
import com.example.inventory_service.dto.SystemAlertEvent;
import com.example.inventory_service.messaging.InventoryAlertScheduler;
import com.example.inventory_service.service.IngredientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

	private final IngredientService service;
	private final InventoryAlertScheduler alertScheduler;

	public IngredientController(IngredientService service, InventoryAlertScheduler alertScheduler) {
		this.service = service;
		this.alertScheduler = alertScheduler;
	}

	@GetMapping
	public ResponseEntity<List<IngredientResponse>> getAll() {
		return ResponseEntity.ok(service.getAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<IngredientResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getById(id));
	}

	@GetMapping("/search")
	public ResponseEntity<List<IngredientResponse>> search(@RequestParam String name) {
		return ResponseEntity.ok(service.searchByName(name));
	}

	@GetMapping("/low-stock")
	public ResponseEntity<List<IngredientResponse>> getLowStock() {
		return ResponseEntity.ok(service.getLowStockIngredients());
	}

	@GetMapping("/filter")
	public ResponseEntity<Page<IngredientResponse>> filterAndPage(
		@RequestParam(required = false) String name,
		@RequestParam(required = false) Boolean active,
		@RequestParam(required = false) Boolean lowStock,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		return ResponseEntity.ok(service.filterAndPage(name, active, lowStock, page, size));
	}

	@GetMapping("/transactions")
	public ResponseEntity<List<InventoryTransactionResponse>> getTransactions() {
		return ResponseEntity.ok(service.getRecentTransactions());
	}

	@GetMapping("/menu-item/{menuItemId}")
	public ResponseEntity<MenuItemSummaryResponse> getMenuItem(@PathVariable Long menuItemId) {
		return ResponseEntity.ok(service.getMenuItemFromMenuService(menuItemId));
	}

	@PostMapping
	public ResponseEntity<IngredientResponse> create(@Valid @RequestBody IngredientRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<IngredientResponse> update(
		@PathVariable Long id,
		@Valid @RequestBody IngredientRequest request
	) {
		return ResponseEntity.ok(service.update(id, request));
	}

	@PostMapping("/{id}/movement")
	public ResponseEntity<IngredientResponse> adjustStock(
		@PathVariable Long id,
		@Valid @RequestBody StockMovementRequest request
	) {
		return ResponseEntity.ok(service.adjustStock(id, request));
	}

	@PostMapping("/check-alerts")
	public ResponseEntity<SystemAlertEvent> triggerAlertCheck() {
		return ResponseEntity.ok(alertScheduler.checkAndPublishLowStockAlerts());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
