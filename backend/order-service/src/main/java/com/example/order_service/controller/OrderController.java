package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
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

	// 4. Cau C: Tao phieu goi mon / hoa don chuan RESTful POST /api/orders
	@PostMapping
	public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
		OrderResponseDTO response = orderService.createOrderSlip(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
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

	// 7. Cau B: Kiem tra giao tiep dong bo goi sang Menu Service qua MenuClient (RestClient)
	@GetMapping("/menu-item/{id}")
	public ResponseEntity<MenuItemResponse> getMenuItem(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getMenuItem(id));
	}

	// Giu tuong thich endpoint cu /api/orders/product/{id}
	@GetMapping("/product/{id}")
	public ResponseEntity<MenuItemResponse> getProduct(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getMenuItem(id));
	}
}
