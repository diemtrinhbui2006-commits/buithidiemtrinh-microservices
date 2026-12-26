package com.example.order_service.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.example.order_service.client.MenuClient;
import com.example.order_service.dto.MenuItemResponse;
import com.example.order_service.dto.OrderItemRequestDTO;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.dto.QrGuestOrderRequest;
import com.example.order_service.entity.DiningTable;
import com.example.order_service.entity.QrGuestOrder;
import com.example.order_service.entity.QrGuestOrderItem;
import com.example.order_service.entity.QrTableToken;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.QrGuestOrderRepository;
import com.example.order_service.repository.QrTableTokenRepository;
import com.example.order_service.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QrGuestOrderService {

	private final QrTableTokenRepository tokenRepository;
	private final QrGuestOrderRepository guestOrderRepository;
	private final TableRepository tableRepository;
	private final MenuClient menuClient;
	private final OrderService orderService;

	public QrGuestOrderService(
		QrTableTokenRepository tokenRepository,
		QrGuestOrderRepository guestOrderRepository,
		TableRepository tableRepository,
		MenuClient menuClient,
		OrderService orderService
	) {
		this.tokenRepository = tokenRepository;
		this.guestOrderRepository = guestOrderRepository;
		this.tableRepository = tableRepository;
		this.menuClient = menuClient;
		this.orderService = orderService;
	}

	@Transactional
	public List<QrTableToken> listOrEnsureTokens() {
		List<DiningTable> tables = tableRepository.findAll();
		for (DiningTable table : tables) {
			tokenRepository.findByTableNumber(table.getTableNumber()).orElseGet(() -> {
				String code = "QR-B" + table.getTableNumber() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
				return tokenRepository.save(new QrTableToken(null, table.getTableNumber(), code, true));
			});
		}
		return tokenRepository.findAllByOrderByTableNumberAsc();
	}

	@Transactional
	public QrTableToken regenerateToken(Integer tableNumber) {
		tableRepository.findByTableNumber(tableNumber)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn số: " + tableNumber));
		QrTableToken existing = tokenRepository.findByTableNumber(tableNumber)
			.orElseGet(() -> new QrTableToken(null, tableNumber, "", true));
		existing.setToken("QR-B" + tableNumber + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
		existing.setActive(true);
		return tokenRepository.save(existing);
	}

	public Map<String, Object> validateGuestToken(String token) {
		QrTableToken qrToken = tokenRepository.findByTokenAndActiveTrue(token)
			.orElseThrow(() -> new ResourceNotFoundException("Mã QR gọi món không hợp lệ hoặc đã hết hạn!"));
		DiningTable table = tableRepository.findByTableNumber(qrToken.getTableNumber())
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn cho mã QR này!"));

		Map<String, Object> result = new LinkedHashMap<>();
		result.put("valid", true);
		result.put("token", qrToken.getToken());
		result.put("tableNumber", table.getTableNumber());
		result.put("tableName", table.getName());
		result.put("location", table.getLocation());
		return result;
	}

	@Transactional
	public QrGuestOrder submitGuestOrder(String token, QrGuestOrderRequest request) {
		QrTableToken qrToken = tokenRepository.findByTokenAndActiveTrue(token)
			.orElseThrow(() -> new ResourceNotFoundException("Mã QR gọi món không hợp lệ!"));

		QrGuestOrder guestOrder = new QrGuestOrder();
		guestOrder.setToken(qrToken.getToken());
		guestOrder.setTableNumber(qrToken.getTableNumber());
		guestOrder.setCustomerName(
			request.customerName() != null && !request.customerName().isBlank()
				? request.customerName().trim()
				: "Khách bàn " + qrToken.getTableNumber()
		);
		guestOrder.setCustomerPhone(request.customerPhone());
		guestOrder.setNote(request.note());
		guestOrder.setStatus("QUEUED");

		BigDecimal total = BigDecimal.ZERO;
		for (OrderItemRequestDTO itemDto : request.items()) {
			MenuItemResponse menuItem = menuClient.getById(itemDto.getMenuItemId());
			if (menuItem == null) {
				throw new ResourceNotFoundException("Món ID " + itemDto.getMenuItemId() + " không tồn tại!");
			}
			if (Boolean.FALSE.equals(menuItem.isAvailable())) {
				throw new BusinessException("Món '" + menuItem.name() + "' hiện đã tạm ngưng phục vụ!");
			}
			String resolvedSize = itemDto.getSize() != null && !itemDto.getSize().isBlank() ? itemDto.getSize().trim().toUpperCase() : "L";
			BigDecimal unitPrice = SizePricingHelper.resolveUnitPrice(menuItem.price(), resolvedSize, menuItem.categoryName());
			BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
			total = total.add(subtotal);

			QrGuestOrderItem guestItem = new QrGuestOrderItem();
			guestItem.setMenuItemId(itemDto.getMenuItemId());
			guestItem.setProductName(menuItem.name());
			guestItem.setUnitPrice(unitPrice);
			guestItem.setQuantity(itemDto.getQuantity());
			guestItem.setSize(resolvedSize);
			guestItem.setSugarLevel(itemDto.getSugarLevel() != null ? itemDto.getSugarLevel() : "100%");
			guestItem.setIceLevel(itemDto.getIceLevel() != null ? itemDto.getIceLevel() : "100%");
			guestItem.setToppingNotes(itemDto.getToppingNotes());
			guestItem.setSubtotal(subtotal);
			guestOrder.addItem(guestItem);
		}
		guestOrder.setEstimatedTotal(total);
		return guestOrderRepository.save(guestOrder);
	}

	public List<QrGuestOrder> listGuestOrders(String status) {
		if (status != null && !status.isBlank()) {
			return guestOrderRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase());
		}
		return guestOrderRepository.findAllByOrderByCreatedAtDesc();
	}

	@Transactional
	public Map<String, Object> approveGuestOrder(Long id) {
		QrGuestOrder guestOrder = guestOrderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn QR ID: " + id));
		if (!"QUEUED".equalsIgnoreCase(guestOrder.getStatus())) {
			throw new BusinessException("Đơn QR này đã được xử lý trước đó (" + guestOrder.getStatus() + ")");
		}

		List<OrderItemRequestDTO> orderItems = guestOrder.getItems().stream()
			.map(item -> new OrderItemRequestDTO(
				item.getMenuItemId(),
				item.getQuantity(),
				item.getSize(),
				item.getSugarLevel(),
				item.getIceLevel(),
				item.getToppingNotes()
			))
			.toList();

		OrderRequestDTO orderRequest = new OrderRequestDTO(
			guestOrder.getTableNumber(),
			guestOrder.getCustomerName(),
			guestOrder.getCustomerPhone(),
			"DINE_IN",
			orderItems
		);
		OrderResponseDTO createdOrder = orderService.createOrderSlip(orderRequest);

		guestOrder.setStatus("APPROVED");
		guestOrder.setApprovedOrderId(createdOrder.getOrderId());
		guestOrder.setApprovedOrderCode(createdOrder.getOrderCode());
		QrGuestOrder saved = guestOrderRepository.save(guestOrder);

		Map<String, Object> result = new LinkedHashMap<>();
		result.put("guestOrder", saved);
		result.put("createdOrder", createdOrder);
		return result;
	}

	@Transactional
	public QrGuestOrder rejectGuestOrder(Long id) {
		QrGuestOrder guestOrder = guestOrderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn QR ID: " + id));
		if (!"QUEUED".equalsIgnoreCase(guestOrder.getStatus())) {
			throw new BusinessException("Đơn QR này đã được xử lý trước đó!");
		}
		guestOrder.setStatus("REJECTED");
		return guestOrderRepository.save(guestOrder);
	}
}
