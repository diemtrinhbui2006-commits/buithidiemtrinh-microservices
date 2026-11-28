package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.entity.DiningTable;
import com.example.order_service.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/tables")
public class TableController {

	private final TableService service;

	public TableController(TableService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<DiningTable>> getAll() {
		return ResponseEntity.ok(service.getAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<DiningTable> getById(@PathVariable Long id) {
		return service.getById(id)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@GetMapping("/number/{tableNumber}")
	public ResponseEntity<DiningTable> getByTableNumber(@PathVariable Integer tableNumber) {
		return service.getByTableNumber(tableNumber)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<DiningTable> create(@Valid @RequestBody DiningTable table) {
		DiningTable created = service.create(table);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/number/{tableNumber}/status")
	public ResponseEntity<DiningTable> updateStatus(@PathVariable Integer tableNumber, @RequestBody Map<String, String> body) {
		String status = body.get("status");
		if (status == null || status.isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		return service.updateStatus(tableNumber, status)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}
}
