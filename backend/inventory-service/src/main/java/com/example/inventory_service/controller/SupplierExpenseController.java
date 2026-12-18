package com.example.inventory_service.controller;

import java.util.List;
import java.util.Map;

import com.example.inventory_service.dto.SupplierExpenseDto;
import com.example.inventory_service.entity.Expense;
import com.example.inventory_service.entity.Supplier;
import com.example.inventory_service.service.SupplierExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SupplierExpenseController {

	private final SupplierExpenseService service;

	public SupplierExpenseController(SupplierExpenseService service) {
		this.service = service;
	}

	@GetMapping("/suppliers")
	public List<Supplier> getAllSuppliers() {
		return service.getAllSuppliers();
	}

	@PostMapping("/suppliers")
	public ResponseEntity<Supplier> createSupplier(@Valid @RequestBody SupplierExpenseDto.SupplierRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createSupplier(request));
	}

	@PutMapping("/suppliers/{id}")
	public Supplier updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierExpenseDto.SupplierRequest request) {
		return service.updateSupplier(id, request);
	}

	@DeleteMapping("/suppliers/{id}")
	public ResponseEntity<Map<String, String>> deleteSupplier(@PathVariable Long id) {
		service.deleteSupplier(id);
		return ResponseEntity.ok(Map.of("message", "Đã xóa nhà cung cấp ID: " + id));
	}

	@GetMapping("/expenses")
	public List<Expense> getAllExpenses() {
		return service.getAllExpenses();
	}

	@PostMapping("/expenses")
	public ResponseEntity<Expense> createExpense(@Valid @RequestBody SupplierExpenseDto.ExpenseRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createExpense(request));
	}
}
