package com.example.order_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.order_service.client.MenuClient;
import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderItemRequestDTO;
import com.example.order_service.dto.OrderItemResponseDTO;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.entity.DiningTable;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final TableRepository tableRepository;
	private final MenuClient menuClient;

	public OrderService(OrderRepository orderRepository, TableRepository tableRepository, MenuClient menuClient) {
		this.orderRepository = orderRepository;
		this.tableRepository = tableRepository;
		this.menuClient = menuClient;
	}

	// Goi Menu Service qua MenuClient (Cau B - RestClient)
	public MenuItemResponse getMenuItem(Long menuItemId) {
		return menuClient.getById(menuItemId);
	}

	public OrderResponseDTO toOrderResponseDTO(Order order, String message) {
		List<OrderItemResponseDTO> itemDtos = order.getItems() == null
			? List.of()
			: order.getItems().stream()
				.map(item -> new OrderItemResponseDTO(
					item.getProductId(),
					item.getProductName(),
					item.getUnitPrice(),
					item.getQuantity(),
					item.getSize(),
					item.getSugarLevel(),
					item.getIceLevel(),
					item.getToppingNotes(),
					item.getSubtotal()
				))
				.toList();

		OrderResponseDTO dto = new OrderResponseDTO(
			order.getId(),
			order.getOrderCode(),
			order.getCustomerName(),
			order.getCustomerPhone(),
			order.getTableNumber(),
			order.getOrderType(),
			order.getStatus(),
			order.getCreatedAt(),
			itemDtos,
			order.getTotalAmount()
		);
		if (message != null) {
			dto.setMessage(message);
		}
		return dto;
	}

	public List<OrderResponseDTO> getAllOrderResponses() {
		return orderRepository.findByOrderByCreatedAtDesc()
			.stream()
			.map(order -> toOrderResponseDTO(order, "Lấy thông tin phiếu gọi món thành công"))
			.toList();
	}

	public OrderResponseDTO getOrderResponseById(Long id) {
		Order order = orderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món với ID: " + id));
		return toOrderResponseDTO(order, "Lấy chi tiết phiếu gọi món thành công");
	}

	public List<Order> getAllOrders() {
		return orderRepository.findByOrderByCreatedAtDesc();
	}

	public Optional<Order> getOrderById(Long id) {
		return orderRepository.findById(id);
	}

	public Optional<Order> getOrderByCode(String orderCode) {
		return orderRepository.findByOrderCode(orderCode);
	}

	public List<Order> getOrdersByStatus(String status) {
		return orderRepository.findByStatus(status);
	}

	// ==================== NGHIEP VU LAB 03 (CAU C) ====================
	// "Khách hàng gọi món. Kiểm tra thông tin món, lấy đơn giá, tính tổng tiền và tạo phiếu gọi món."
	@Transactional
	public OrderResponseDTO createOrderSlip(OrderRequestDTO request) {
		// 1. Kiem tra ban neu khach ngoi tai ban (DINE_IN)
		DiningTable table = null;
		if (request.getTableNumber() != null) {
			table = tableRepository.findByTableNumber(request.getTableNumber())
				.orElseThrow(() -> new ResourceNotFoundException("Bàn số " + request.getTableNumber() + " không tồn tại trong quán!"));
		}

		Order order = new Order();
		order.setOrderCode("ORD-" + System.currentTimeMillis() % 1000000);
		order.setCustomerName(
			request.getCustomerName() != null && !request.getCustomerName().isBlank()
				? request.getCustomerName()
				: "Khách lẻ"
		);
		order.setCustomerPhone(request.getCustomerPhone());
		order.setTableNumber(request.getTableNumber());
		order.setOrderType(
			request.getTableNumber() == null
				? "TAKE_AWAY"
				: (request.getOrderType() != null && !request.getOrderType().isBlank() ? request.getOrderType() : "DINE_IN")
		);
		order.setStatus("PREPARING");
		order.setCreatedAt(LocalDateTime.now());

		List<OrderItemResponseDTO> responseItems = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;

		// 2. Kiem tra thong tin tung mon tu Menu Service qua MenuClient (RestClient)
		for (OrderItemRequestDTO itemDto : request.getItems()) {
			MenuItemResponse menuItem = menuClient.getById(itemDto.getMenuItemId());
			if (menuItem == null) {
				throw new ResourceNotFoundException("Món nước với mã ID " + itemDto.getMenuItemId() + " không tồn tại trên thực đơn!");
			}

			// Kiem tra tinh trang con hang hay khong
			if (Boolean.FALSE.equals(menuItem.isAvailable())) {
				throw new BusinessException("Món '" + menuItem.name() + "' (ID: " + itemDto.getMenuItemId() + ") hiện đã hết hàng hoặc ngưng phục vụ!");
			}

			// Lay don gia chuan tu Menu Service
			BigDecimal unitPrice = menuItem.price() != null ? menuItem.price() : BigDecimal.ZERO;

			// Tinh tong tien mon: unitPrice * quantity
			BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
			total = total.add(subtotal);

			OrderItem orderItem = new OrderItem(
				null,
				itemDto.getMenuItemId(),
				menuItem.name(),
				unitPrice,
				itemDto.getQuantity(),
				itemDto.getSize() != null ? itemDto.getSize() : "M",
				itemDto.getSugarLevel() != null ? itemDto.getSugarLevel() : "100%",
				itemDto.getIceLevel() != null ? itemDto.getIceLevel() : "100%",
				itemDto.getToppingNotes(),
				subtotal
			);
			order.addItem(orderItem);

			responseItems.add(new OrderItemResponseDTO(
				itemDto.getMenuItemId(),
				menuItem.name(),
				unitPrice,
				itemDto.getQuantity(),
				orderItem.getSize(),
				orderItem.getSugarLevel(),
				orderItem.getIceLevel(),
				orderItem.getToppingNotes(),
				subtotal
			));
		}

		// Cap nhat tong tien toan hoa don
		order.setTotalAmount(total);
		Order savedOrder = orderRepository.save(order);

		// Cap nhat trang thai ban sang OCCUPIED (Dang co khach ngoi) neu co chon ban
		if (table != null) {
			table.setStatus("OCCUPIED");
			tableRepository.save(table);
		}

		return new OrderResponseDTO(
			savedOrder.getId(),
			savedOrder.getOrderCode(),
			savedOrder.getCustomerName(),
			savedOrder.getCustomerPhone(),
			savedOrder.getTableNumber(),
			savedOrder.getOrderType(),
			savedOrder.getStatus(),
			savedOrder.getCreatedAt(),
			responseItems,
			savedOrder.getTotalAmount()
		);
	}

	@Transactional
	public OrderResponseDTO updateOrderStatusResponse(Long id, String status) {
		if (status == null || status.isBlank()) {
			throw new BusinessException("Trạng thái đơn hàng không được để trống!");
		}
		Order existing = orderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món với ID: " + id));

		String normalizedStatus = status.trim().toUpperCase();
		existing.setStatus(normalizedStatus);
		Order saved = orderRepository.save(existing);

		// Giai phong ban ve EMPTY khi don da hoan thanh hoac huy
		if (("COMPLETED".equals(normalizedStatus) || "CANCELLED".equals(normalizedStatus)) && saved.getTableNumber() != null) {
			tableRepository.findByTableNumber(saved.getTableNumber()).ifPresent(table -> {
				table.setStatus("EMPTY");
				tableRepository.save(table);
			});
		}

		return toOrderResponseDTO(saved, "Cập nhật trạng thái phiếu gọi món thành công");
	}

	@Transactional
	public void deleteOrderById(Long id) {
		Order existing = orderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món với ID: " + id));
		orderRepository.delete(existing);
	}
}
