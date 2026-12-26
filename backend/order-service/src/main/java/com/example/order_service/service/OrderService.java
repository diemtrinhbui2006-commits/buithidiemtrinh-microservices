package com.example.order_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.example.order_service.client.MenuClient;
import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderItemRequestDTO;
import com.example.order_service.dto.OrderItemResponseDTO;
import com.example.order_service.dto.OrderPlacedEvent;
import com.example.order_service.dto.OrderPlacedItem;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.entity.DiningTable;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.messaging.OrderEventProducer;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.TableRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private static final Set<String> ALLOWED_ORDER_STATUSES = Set.of("PENDING", "PREPARING", "COMPLETED", "CANCELLED");

	private final OrderRepository orderRepository;
	private final TableRepository tableRepository;
	private final MenuClient menuClient;
	private final OrderEventProducer orderEventProducer;

	public OrderService(
		OrderRepository orderRepository,
		TableRepository tableRepository,
		MenuClient menuClient,
		OrderEventProducer orderEventProducer
	) {
		this.orderRepository = orderRepository;
		this.tableRepository = tableRepository;
		this.menuClient = menuClient;
		this.orderEventProducer = orderEventProducer;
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

	public Page<OrderResponseDTO> filterOrderResponses(
		String status,
		String orderType,
		String keyword,
		int page,
		int size
	) {
		PageRequest pageable = PageRequest.of(
			Math.max(0, page),
			Math.min(Math.max(1, size), 100),
			Sort.by(Sort.Direction.DESC, "createdAt")
		);
		return orderRepository.filterOrders(status, orderType, keyword, pageable)
			.map(order -> toOrderResponseDTO(order, "Lấy thông tin phiếu gọi món thành công"));
	}

	// ==================== NGHIEP VU LAB 03 + LAB 04 (CAU D) ====================
	// 1. Dong bo (RestClient): Kiem tra mon, ton kho, lay don gia, tinh tong tien, tao phieu goi mon
	// 2. Bat dong bo (RabbitMQ): Gui su kien OrderPlacedEvent sang Menu Service de tru ton kho & tang luot goi
	@Transactional
	public OrderResponseDTO createOrderSlip(OrderRequestDTO request) {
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
		List<OrderPlacedItem> eventItems = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;

		// 1. Kiem tra thong tin tung mon tu Menu Service qua MenuClient (RestClient)
		for (OrderItemRequestDTO itemDto : request.getItems()) {
			MenuItemResponse menuItem = menuClient.getById(itemDto.getMenuItemId());
			if (menuItem == null) {
				throw new ResourceNotFoundException("Món nước với mã ID " + itemDto.getMenuItemId() + " không tồn tại trên thực đơn!");
			}

			if (Boolean.FALSE.equals(menuItem.isAvailable())) {
				throw new BusinessException("Món '" + menuItem.name() + "' (ID: " + itemDto.getMenuItemId() + ") hiện đã hết hàng hoặc ngưng phục vụ!");
			}

			if (menuItem.stockQuantity() != null && menuItem.stockQuantity() < itemDto.getQuantity()) {
				throw new BusinessException("Món '" + menuItem.name() + "' chỉ còn " + menuItem.stockQuantity() + " phần!");
			}

			String resolvedSize = (itemDto.getSize() != null && !itemDto.getSize().isBlank()) ? itemDto.getSize().trim().toUpperCase() : "L";
			String resolvedSugar = (itemDto.getSugarLevel() != null && !itemDto.getSugarLevel().isBlank()) ? itemDto.getSugarLevel().trim() : "100%";
			String resolvedIce = (itemDto.getIceLevel() != null && !itemDto.getIceLevel().isBlank()) ? itemDto.getIceLevel().trim() : "100%";

			BigDecimal unitPrice = SizePricingHelper.resolveUnitPrice(menuItem.price(), resolvedSize, menuItem.categoryName());
			BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
			total = total.add(subtotal);

			OrderItem orderItem = new OrderItem(
				null,
				itemDto.getMenuItemId(),
				menuItem.name(),
				unitPrice,
				itemDto.getQuantity(),
				resolvedSize,
				resolvedSugar,
				resolvedIce,
				itemDto.getToppingNotes(),
				subtotal
			);
			order.addItem(orderItem);

			eventItems.add(new OrderPlacedItem(
				itemDto.getMenuItemId(),
				menuItem.name(),
				itemDto.getQuantity(),
				resolvedSize,
				resolvedSugar,
				resolvedIce
			));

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

		order.setTotalAmount(total);
		Order savedOrder = orderRepository.save(order);

		if (table != null) {
			table.setStatus("OCCUPIED");
			tableRepository.save(table);
		}

		// 2. Gui thong diep bat dong bo sang Menu Service qua RabbitMQ
		OrderPlacedEvent event = new OrderPlacedEvent(
			savedOrder.getId(),
			savedOrder.getOrderCode(),
			savedOrder.getTableNumber(),
			eventItems
		);
		orderEventProducer.sendOrderPlacedEvent(event);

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
		String normalizedStatus = status.trim().toUpperCase();
		if (!ALLOWED_ORDER_STATUSES.contains(normalizedStatus)) {
			throw new BusinessException("Trạng thái không hợp lệ (chỉ chấp nhận: PENDING, PREPARING, COMPLETED, CANCELLED)");
		}

		Order existing = orderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món với ID: " + id));

		if (normalizedStatus.equalsIgnoreCase(existing.getStatus())) {
			return toOrderResponseDTO(existing, "Đơn hàng đã ở trạng thái " + normalizedStatus + " trước đó");
		}
		if ("CANCELLED".equalsIgnoreCase(existing.getStatus())) {
			throw new BusinessException("Đơn hàng đã bị hủy, không thể thay đổi trạng thái!");
		}
		if ("COMPLETED".equalsIgnoreCase(existing.getStatus()) && !"CANCELLED".equals(normalizedStatus)) {
			throw new BusinessException("Đơn hàng đã hoàn tất, không thể chuyển về trạng thái trước đó!");
		}

		existing.setStatus(normalizedStatus);
		Order saved = orderRepository.save(existing);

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
		if ("COMPLETED".equalsIgnoreCase(existing.getStatus())) {
			throw new BusinessException("Không được phép xóa phiếu gọi món đã hoàn tất!");
		}
		orderRepository.delete(existing);
	}
}
