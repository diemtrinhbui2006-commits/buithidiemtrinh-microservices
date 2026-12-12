package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.dto.SystemAlertEvent;
import com.example.order_service.messaging.OrderAlertScheduler;
import com.example.order_service.messaging.SystemAlertConsumer;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final OrderAlertScheduler alertScheduler;
	private final SystemAlertConsumer alertConsumer;

	public OrderController(
		OrderService orderService,
		OrderAlertScheduler alertScheduler,
		SystemAlertConsumer alertConsumer
	) {
		this.orderService = orderService;
		this.alertScheduler = alertScheduler;
		this.alertConsumer = alertConsumer;
	}

	// 1. Lay danh sach tat ca don hang (DTO)
	@GetMapping
	public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
		return ResponseEntity.ok(orderService.getAllOrderResponses());
	}

	// 1b. Tim kiem, loc theo trang thai / hinh thuc va phan trang don hang
	@GetMapping("/filter")
	public ResponseEntity<Page<OrderResponseDTO>> filterOrders(
		@RequestParam(required = false) String status,
		@RequestParam(required = false) String orderType,
		@RequestParam(required = false) String keyword,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		return ResponseEntity.ok(orderService.filterOrderResponses(status, orderType, keyword, page, size));
	}

	// 2. Lay chi tiet don hang theo ID (DTO + Exception 404)
	@GetMapping("/{id}")
	public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getOrderResponseById(id));
	}

	// 3. Tao phieu goi mon / hoa don chuan RESTful POST /api/orders (RestClient + RabbitMQ)
	@PostMapping
	public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
		OrderResponseDTO response = orderService.createOrderSlip(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// 4. Cap nhat trang thai don hang (PENDING, PREPARING, COMPLETED, CANCELLED)
	@PutMapping("/{id}/status")
	public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusBody) {
		return ResponseEntity.ok(orderService.updateOrderStatusResponse(id, statusBody.get("status")));
	}

	// 5. Xoa don hang theo ID
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		orderService.deleteOrderById(id);
		return ResponseEntity.noContent().build();
	}

	// 6. Kiem tra giao tiep dong bo goi sang Menu Service qua MenuClient (RestClient)
	@GetMapping("/menu-item/{id}")
	public ResponseEntity<MenuItemResponse> getMenuItem(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.getMenuItem(id));
	}

	// 7. Lab 05 Cau C.4: Kich hoat kiem tra don cho & xem danh sach canh bao RabbitMQ
	@PostMapping("/check-pending-alerts")
	public ResponseEntity<SystemAlertEvent> triggerPendingAlert() {
		return ResponseEntity.ok(alertScheduler.checkAndPublishPendingOrderAlerts());
	}

	@GetMapping("/alerts")
	public ResponseEntity<List<SystemAlertEvent>> getRecentAlerts() {
		return ResponseEntity.ok(alertConsumer.getRecentAlerts());
	}
}
