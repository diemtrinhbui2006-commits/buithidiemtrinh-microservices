package com.example.order_service.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class OrderRequestDTO {

	@Positive(message = "Số bàn phải lớn hơn 0")
	private Integer tableNumber;

	@Size(max = 100, message = "Tên khách hàng tối đa 100 ký tự")
	private String customerName;

	@Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
	private String customerPhone;

	private String orderType = "DINE_IN"; // DINE_IN (tai ban), TAKE_AWAY (mang ve)

	@NotEmpty(message = "Phiếu gọi món phải có ít nhất 1 món nước")
	private List<@NotNull(message = "Món gọi không được null") @Valid OrderItemRequestDTO> items;

	public OrderRequestDTO() {
	}

	public OrderRequestDTO(Integer tableNumber, String customerName, String customerPhone, String orderType, List<OrderItemRequestDTO> items) {
		this.tableNumber = tableNumber;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.orderType = orderType;
		this.items = items;
	}

	public Integer getTableNumber() {
		return tableNumber;
	}

	public void setTableNumber(Integer tableNumber) {
		this.tableNumber = tableNumber;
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

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public List<OrderItemRequestDTO> getItems() {
		return items;
	}

	public void setItems(List<OrderItemRequestDTO> items) {
		this.items = items;
	}
}
