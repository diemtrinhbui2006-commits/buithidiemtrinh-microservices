package com.example.order_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final TableRepository tableRepository;
	private final RestClient restClient;

	public OrderService(OrderRepository orderRepository, TableRepository tableRepository) {
		this.orderRepository = orderRepository;
		this.tableRepository = tableRepository;
		this.restClient = RestClient.builder()
			.baseUrl("http://localhost:8081")
			.build();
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

	// ==================== NGHIEP VU LAB 03 ====================
	// "Khách hàng gọi món. Kiểm tra thông tin món, lấy đơn giá, tính tổng tiền và tạo phiếu gọi món."
	@Transactional
	public OrderResponseDTO createOrderSlip(OrderRequestDTO request) {
		// 1. Kiem tra ban co hop le khong
		DiningTable table = tableRepository.findByTableNumber(request.getTableNumber())
			.orElseThrow(() -> new ResourceNotFoundException("Bàn số " + request.getTableNumber() + " không tồn tại trong quán!"));

		Order order = new Order();
		order.setOrderCode("ORD-" + System.currentTimeMillis() % 1000000);
		order.setCustomerName(request.getCustomerName());
		order.setCustomerPhone(request.getCustomerPhone());
		order.setTableNumber(request.getTableNumber());
		order.setOrderType(request.getOrderType() != null ? request.getOrderType() : "DINE_IN");
		order.setStatus("PREPARING");
		order.setCreatedAt(LocalDateTime.now());

		List<OrderItemResponseDTO> responseItems = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;

		// 2. Kiem tra thong tin tung mon tu Menu Service qua REST API
		for (OrderItemRequestDTO itemDto : request.getItems()) {
			Map<String, Object> menuItemData = fetchMenuItemFromMenuService(itemDto.getMenuItemId());
			if (menuItemData == null || menuItemData.isEmpty()) {
				throw new ResourceNotFoundException("Món nước với mã ID " + itemDto.getMenuItemId() + " không tồn tại trên thực đơn!");
			}

			// Kiem tra tinh trang con hang hay khong
			Boolean isAvailable = (Boolean) menuItemData.get("isAvailable");
			String productName = (String) menuItemData.get("name");
			if (isAvailable != null && !isAvailable) {
				throw new BusinessException("Món '" + productName + "' (ID: " + itemDto.getMenuItemId() + ") hiện đã hết hàng hoặc ngưng phục vụ!");
			}

			// Lay don gia chuan tu Menu Service
			Number priceNum = (Number) menuItemData.get("price");
			BigDecimal unitPrice = priceNum != null ? new BigDecimal(priceNum.toString()) : BigDecimal.ZERO;

			// Tinh tong tien mon: unitPrice * quantity
			BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
			total = total.add(subtotal);

			OrderItem orderItem = new OrderItem(
				null,
				itemDto.getMenuItemId(),
				productName,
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
				productName,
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

		// Cap nhat trang thai ban sang OCCUPIED (Dang co khach ngoi)
		table.setStatus("OCCUPIED");
		tableRepository.save(table);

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

	// Goi REST API sang Menu Service (Port 8081)
	private Map<String, Object> fetchMenuItemFromMenuService(Long menuItemId) {
		try {
			// Thu goi endpoint /api/menu-items/{id}
			return restClient.get()
				.uri("/api/menu-items/{id}", menuItemId)
				.retrieve()
				.body(new ParameterizedTypeReference<Map<String, Object>>() {});
		} catch (HttpClientErrorException.NotFound e1) {
			try {
				// Fallback goi /api/products/{id}
				return restClient.get()
					.uri("/api/products/{id}", menuItemId)
					.retrieve()
					.body(new ParameterizedTypeReference<Map<String, Object>>() {});
			} catch (HttpClientErrorException.NotFound e2) {
				return null;
			}
		} catch (Exception e) {
			throw new BusinessException("Không thể kết nối tới Menu Service (Port 8081): " + e.getMessage());
		}
	}

	// ==================== CAC PHUONG THUC CU (GIU NGUYEN) ====================
	@Transactional
	public Order createOrder(Order order) {
		if (order.getOrderCode() == null || order.getOrderCode().isBlank()) {
			order.setOrderCode("ORD-" + System.currentTimeMillis() % 1000000);
		}
		if (order.getCreatedAt() == null) {
			order.setCreatedAt(LocalDateTime.now());
		}
		if (order.getStatus() == null || order.getStatus().isBlank()) {
			order.setStatus("PENDING");
		}

		BigDecimal total = BigDecimal.ZERO;
		if (order.getItems() != null && !order.getItems().isEmpty()) {
			for (OrderItem item : order.getItems()) {
				item.setOrder(order);
				if (item.getQuantity() == null || item.getQuantity() <= 0) {
					item.setQuantity(1);
				}
				if (item.getUnitPrice() == null) {
					item.setUnitPrice(BigDecimal.ZERO);
				}
				BigDecimal itemSubtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
				item.setSubtotal(itemSubtotal);
				total = total.add(itemSubtotal);
			}
		}
		order.setTotalAmount(total);

		return orderRepository.save(order);
	}

	@Transactional
	public Optional<Order> updateOrderStatus(Long id, String status) {
		return orderRepository.findById(id).map(existing -> {
			existing.setStatus(status.toUpperCase());
			return orderRepository.save(existing);
		});
	}

	@Transactional
	public boolean deleteOrder(Long id) {
		if (orderRepository.existsById(id)) {
			orderRepository.deleteById(id);
			return true;
		}
		return false;
	}
}
