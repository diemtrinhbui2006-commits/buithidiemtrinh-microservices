package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.QrGuestOrderRequest;
import com.example.order_service.entity.QrGuestOrder;
import com.example.order_service.entity.QrTableToken;
import com.example.order_service.service.QrGuestOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class QrGuestOrderController {

	private final QrGuestOrderService qrGuestOrderService;

	public QrGuestOrderController(QrGuestOrderService qrGuestOrderService) {
		this.qrGuestOrderService = qrGuestOrderService;
	}

	// Admin/Staff endpoints
	@GetMapping("/qr/tokens")
	public List<QrTableToken> getTokens() {
		return qrGuestOrderService.listOrEnsureTokens();
	}

	@PostMapping("/qr/tables/{tableNumber}/token")
	public QrTableToken regenerateToken(@PathVariable Integer tableNumber) {
		return qrGuestOrderService.regenerateToken(tableNumber);
	}

	@GetMapping("/qr/orders")
	public List<QrGuestOrder> listOrders(@RequestParam(required = false) String status) {
		return qrGuestOrderService.listGuestOrders(status);
	}

	@PostMapping("/qr/orders/{id}/approve")
	public Map<String, Object> approveOrder(@PathVariable Long id) {
		return qrGuestOrderService.approveGuestOrder(id);
	}

	@PostMapping("/qr/orders/{id}/reject")
	public QrGuestOrder rejectOrder(@PathVariable Long id) {
		return qrGuestOrderService.rejectGuestOrder(id);
	}

	// Public Guest QR endpoints
	@GetMapping("/guest/qr/{token}")
	public Map<String, Object> getGuestTableInfo(@PathVariable String token) {
		return qrGuestOrderService.validateGuestToken(token);
	}

	@PostMapping("/guest/qr/{token}/orders")
	public ResponseEntity<QrGuestOrder> submitGuestOrder(
		@PathVariable String token,
		@Valid @RequestBody QrGuestOrderRequest request
	) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(qrGuestOrderService.submitGuestOrder(token, request));
	}
}
