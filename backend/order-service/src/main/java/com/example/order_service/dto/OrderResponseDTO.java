package com.example.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponseDTO {

	private Long orderId;
	private String orderCode;
	private String customerName;
	private String customerPhone;
	private Integer tableNumber;
	private String orderType;
	private String status;
	private LocalDateTime createdAt;
	private List<OrderItemResponseDTO> items;
	private BigDecimal totalAmount;
	private String message = "Tạo phiếu gọi món thành công";

	public OrderResponseDTO() {
	}

	public OrderResponseDTO(Long orderId, String orderCode, String customerName, String customerPhone, Integer tableNumber, String orderType, String status, LocalDateTime createdAt, List<OrderItemResponseDTO> items, BigDecimal totalAmount) {
		this.orderId = orderId;
		this.orderCode = orderCode;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.tableNumber = tableNumber;
		this.orderType = orderType;
		this.status = status;
		this.createdAt = createdAt;
		this.items = items;
		this.totalAmount = totalAmount;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerPhone() {
		return customerPhone;
	}

	public void setCustomerPhone(String customerPhone) {
		this.customerPhone = customerPhone;
	}

	public Integer getTableNumber() {
		return tableNumber;
	}

	public void setTableNumber(Integer tableNumber) {
		this.tableNumber = tableNumber;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public List<OrderItemResponseDTO> getItems() {
		return items;
	}

	public void setItems(List<OrderItemResponseDTO> items) {
		this.items = items;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
