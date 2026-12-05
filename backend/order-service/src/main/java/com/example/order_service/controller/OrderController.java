package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

	// 2. Lay danh sach tat ca don hang (DTO)
	@GetMapping
	public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
		return ResponseEntity.ok(orderService.getAllOrderResponses());
	}

	// 3. Lay chi tiet don hang theo ID (DTO + Exception 404)
	@GetMapping("/{id}")
	public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getOrderResponseById(id));
	}

	// 4. Cau C: Tao phieu goi mon / hoa don chuan RESTful POST /api/orders
	@PostMapping
	public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
		OrderResponseDTO response = orderService.createOrderSlip(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// 5. Cap nhat trang thai don hang (PENDING, PREPARING, COMPLETED, CANCELLED)
	@PutMapping("/{id}/status")
	public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusBody) {
		return ResponseEntity.ok(orderService.updateOrderStatusResponse(id, statusBody.get("status")));
	}

	// 6. Xoa don hang theo ID
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		orderService.deleteOrderById(id);
		return ResponseEntity.noContent().build();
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
