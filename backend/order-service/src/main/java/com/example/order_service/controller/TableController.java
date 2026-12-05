package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.TableRequestDTO;
import com.example.order_service.dto.TableResponseDTO;
import com.example.order_service.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tables")
public class TableController {

	private final TableService service;

	public TableController(TableService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<TableResponseDTO>> getAll() {
		return ResponseEntity.ok(service.getAllResponses());
	}

	@GetMapping("/{id}")
	public ResponseEntity<TableResponseDTO> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getResponseById(id));
	}

	@GetMapping("/number/{tableNumber}")
	public ResponseEntity<TableResponseDTO> getByTableNumber(@PathVariable Integer tableNumber) {
		return ResponseEntity.ok(service.getResponseByTableNumber(tableNumber));
	}

	@PostMapping
	public ResponseEntity<TableResponseDTO> create(@Valid @RequestBody TableRequestDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromRequest(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<TableResponseDTO> update(@PathVariable Long id, @Valid @RequestBody TableRequestDTO request) {
		return ResponseEntity.ok(service.updateFromRequest(id, request));
	}

	@PutMapping("/number/{tableNumber}/status")
	public ResponseEntity<TableResponseDTO> updateStatus(@PathVariable Integer tableNumber, @RequestBody Map<String, String> body) {
		return ResponseEntity.ok(service.updateStatusResponse(tableNumber, body.get("status")));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
