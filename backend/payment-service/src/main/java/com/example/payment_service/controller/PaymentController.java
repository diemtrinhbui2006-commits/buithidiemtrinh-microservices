package com.example.payment_service.controller;

import java.util.List;
import java.util.Map;

import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService service;

	public PaymentController(PaymentService service) {
		this.service = service;
	}

	@GetMapping
	public ResponseEntity<List<PaymentResponse>> getAll(@RequestParam(required = false) String status) {
		return ResponseEntity.ok(service.getAll(status));
	}

	@GetMapping("/filter")
	public ResponseEntity<Page<PaymentResponse>> filterAndPage(
		@RequestParam(required = false) String status,
		@RequestParam(required = false) String method,
		@RequestParam(required = false) String keyword,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		return ResponseEntity.ok(service.filterAndPage(status, method, keyword, page, size));
	}

	@GetMapping("/summary")
	public ResponseEntity<Map<String, Object>> getSummary() {
		return ResponseEntity.ok(service.getSummary());
	}

	@GetMapping("/{id}")
	public ResponseEntity<PaymentResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getById(id));
	}

	@GetMapping("/order/{orderId}")
	public ResponseEntity<PaymentResponse> getByOrderId(@PathVariable Long orderId) {
		return ResponseEntity.ok(service.getByOrderId(orderId));
	}

	@PostMapping
	public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.processPayment(request));
	}

	@PutMapping("/{id}/refund")
	public ResponseEntity<PaymentResponse> refundPayment(
		@PathVariable Long id,
		@RequestBody(required = false) Map<String, String> body
	) {
		String note = body != null ? body.get("note") : null;
		return ResponseEntity.ok(service.refundPayment(id, note));
	}
}
