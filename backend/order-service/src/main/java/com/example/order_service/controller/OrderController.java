package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final RestClient restClient;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
		this.restClient = RestClient.builder()
			.baseUrl("http://localhost:8081")
			.build();
	}

	// 1. Nghiep vu Lab 03: Khach hang goi mon -> Kiem tra mon tu Menu Service, tinh tong tien va tao phieu goi mon
	@PostMapping("/order-slip")
	public ResponseEntity<OrderResponseDTO> createOrderSlip(@Valid @RequestBody OrderRequestDTO request) {
		OrderResponseDTO response = orderService.createOrderSlip(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// 2. Lay danh sach tat ca don hang
	@GetMapping
	public ResponseEntity<List<Order>> getAllOrders() {
		return ResponseEntity.ok(orderService.getAllOrders());
	}

	// 3. Lay chi tiet don hang theo ID
	@GetMapping("/{id}")
	public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
		return orderService.getOrderById(id)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	// 4. Tao don hang moi truc tiep
	@PostMapping
	public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
		Order created = orderService.createOrder(order);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	// 5. Cap nhat trang thai don hang (PENDING, PREPARING, COMPLETED, CANCELLED)
	@PutMapping("/{id}/status")
	public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusBody) {
		String status = statusBody.get("status");
		if (status == null || status.isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		return orderService.updateOrderStatus(id, status)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	// 6. Xoa don hang theo ID
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		if (orderService.deleteOrder(id)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

	// 7. Giao tiep goi sang Menu Service (Port 8081) qua RestClient
	@GetMapping("/product/{id}")
	public ResponseEntity<String> getProduct(@PathVariable int id) {
		try {
			String product = restClient.get()
				.uri("/api/menu-items/{id}", id)
				.retrieve()
				.body(String.class);
			return ResponseEntity.ok(product);
		} catch (HttpClientErrorException.NotFound e1) {
			try {
				String fallback = restClient.get()
					.uri("/api/products/{id}", id)
					.retrieve()
					.body(String.class);
				return ResponseEntity.ok(fallback);
			} catch (HttpClientErrorException.NotFound e2) {
				return ResponseEntity.notFound().build();
			}
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body("{\"error\": \"Không thể kết nối đến Menu Service: " + e.getMessage() + "\"}");
		}
	}
}
