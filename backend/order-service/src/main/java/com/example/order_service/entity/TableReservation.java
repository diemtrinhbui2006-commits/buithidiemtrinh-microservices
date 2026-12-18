package com.example.order_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "table_reservations")
public class TableReservation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "Số bàn không được để trống")
	@Column(name = "table_number", nullable = false)
	private Integer tableNumber;

	@Column(name = "table_name", columnDefinition = "NVARCHAR(60)")
	private String tableName;

	@NotBlank(message = "Tên khách hàng không được để trống")
	@Column(name = "customer_name", nullable = false, columnDefinition = "NVARCHAR(100)")
	private String customerName;

	@Column(name = "customer_phone", length = 20)
	private String customerPhone;

	@Min(value = 1, message = "Số khách phải từ 1 trở lên")
	@Column(name = "party_size", nullable = false)
	private Integer partySize = 2;

	@NotNull(message = "Thời gian đặt bàn không được để trống")
	@Column(name = "reserved_at", nullable = false)
	private LocalDateTime reservedAt;

	@Column(length = 30, nullable = false)
	private String status = "BOOKED"; // BOOKED, SEATED, CANCELLED

	@Column(columnDefinition = "NVARCHAR(255)")
	private String note;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public TableReservation() {
	}

	public TableReservation(
		Long id,
		Integer tableNumber,
		String tableName,
		String customerName,
		String customerPhone,
		Integer partySize,
		LocalDateTime reservedAt,
		String status,
		String note
	) {
		this.id = id;
		this.tableNumber = tableNumber;
		this.tableName = tableName;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.partySize = partySize;
		this.reservedAt = reservedAt;
		this.status = status;
		this.note = note;
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getTableNumber() {
		return tableNumber;
	}

	public void setTableNumber(Integer tableNumber) {
		this.tableNumber = tableNumber;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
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

	public Integer getPartySize() {
		return partySize;
	}

	public void setPartySize(Integer partySize) {
		this.partySize = partySize;
	}

	public LocalDateTime getReservedAt() {
		return reservedAt;
	}

	public void setReservedAt(LocalDateTime reservedAt) {
		this.reservedAt = reservedAt;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
