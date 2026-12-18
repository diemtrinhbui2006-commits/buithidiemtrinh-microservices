package com.example.order_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "qr_guest_orders")
public class QrGuestOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String token;

	@Column(name = "table_number", nullable = false)
	private Integer tableNumber;

	@Column(name = "customer_name", columnDefinition = "NVARCHAR(100)")
	private String customerName;

	@Column(name = "customer_phone", length = 20)
	private String customerPhone;

	@Column(columnDefinition = "NVARCHAR(255)")
	private String note;

	@Column(name = "estimated_total", nullable = false, precision = 12, scale = 2)
	private BigDecimal estimatedTotal = BigDecimal.ZERO;

	@Column(nullable = false, length = 30)
	private String status = "QUEUED"; // QUEUED, APPROVED, REJECTED

	@Column(name = "approved_order_id")
	private Long approvedOrderId;

	@Column(name = "approved_order_code", length = 50)
	private String approvedOrderCode;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@OneToMany(mappedBy = "guestOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<QrGuestOrderItem> items = new ArrayList<>();

	public QrGuestOrder() {
	}

	public void addItem(QrGuestOrderItem item) {
		items.add(item);
		item.setGuestOrder(this);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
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

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public BigDecimal getEstimatedTotal() {
		return estimatedTotal;
	}

	public void setEstimatedTotal(BigDecimal estimatedTotal) {
		this.estimatedTotal = estimatedTotal;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getApprovedOrderId() {
		return approvedOrderId;
	}

	public void setApprovedOrderId(Long approvedOrderId) {
		this.approvedOrderId = approvedOrderId;
	}

	public String getApprovedOrderCode() {
		return approvedOrderCode;
	}

	public void setApprovedOrderCode(String approvedOrderCode) {
		this.approvedOrderCode = approvedOrderCode;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public List<QrGuestOrderItem> getItems() {
		return items;
	}

	public void setItems(List<QrGuestOrderItem> items) {
		this.items = items;
	}
}
