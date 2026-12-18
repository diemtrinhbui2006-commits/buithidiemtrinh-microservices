package com.example.order_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "work_shifts")
public class WorkShift {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Tài khoản nhân viên không được để trống")
	@Column(name = "staff_username", nullable = false, length = 60)
	private String staffUsername;

	@NotBlank(message = "Tên nhân viên không được để trống")
	@Column(name = "staff_name", nullable = false, columnDefinition = "NVARCHAR(100)")
	private String staffName;

	@Column(name = "opened_at", nullable = false)
	private LocalDateTime openedAt = LocalDateTime.now();

	@Column(name = "closed_at")
	private LocalDateTime closedAt;

	@NotNull(message = "Tiền đầu ca không được để trống")
	@Column(name = "opening_cash", nullable = false, precision = 12, scale = 2)
	private BigDecimal openingCash = BigDecimal.ZERO;

	@Column(name = "expected_cash", precision = 12, scale = 2)
	private BigDecimal expectedCash = BigDecimal.ZERO;

	@Column(name = "closing_cash", precision = 12, scale = 2)
	private BigDecimal closingCash;

	@Column(length = 20, nullable = false)
	private String status = "OPEN"; // OPEN, CLOSED

	@Column(columnDefinition = "NVARCHAR(255)")
	private String note;

	public WorkShift() {
	}

	public WorkShift(
		Long id,
		String staffUsername,
		String staffName,
		LocalDateTime openedAt,
		LocalDateTime closedAt,
		BigDecimal openingCash,
		BigDecimal expectedCash,
		BigDecimal closingCash,
		String status,
		String note
	) {
		this.id = id;
		this.staffUsername = staffUsername;
		this.staffName = staffName;
		this.openedAt = openedAt != null ? openedAt : LocalDateTime.now();
		this.closedAt = closedAt;
		this.openingCash = openingCash != null ? openingCash : BigDecimal.ZERO;
		this.expectedCash = expectedCash != null ? expectedCash : BigDecimal.ZERO;
		this.closingCash = closingCash;
		this.status = status;
		this.note = note;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getStaffUsername() {
		return staffUsername;
	}

	public void setStaffUsername(String staffUsername) {
		this.staffUsername = staffUsername;
	}

	public String getStaffName() {
		return staffName;
	}

	public void setStaffName(String staffName) {
		this.staffName = staffName;
	}

	public LocalDateTime getOpenedAt() {
		return openedAt;
	}

	public void setOpenedAt(LocalDateTime openedAt) {
		this.openedAt = openedAt;
	}

	public LocalDateTime getClosedAt() {
		return closedAt;
	}

	public void setClosedAt(LocalDateTime closedAt) {
		this.closedAt = closedAt;
	}

	public BigDecimal getOpeningCash() {
		return openingCash;
	}

	public void setOpeningCash(BigDecimal openingCash) {
		this.openingCash = openingCash;
	}

	public BigDecimal getExpectedCash() {
		return expectedCash;
	}

	public void setExpectedCash(BigDecimal expectedCash) {
		this.expectedCash = expectedCash;
	}

	public BigDecimal getClosingCash() {
		return closingCash;
	}

	public void setClosingCash(BigDecimal closingCash) {
		this.closingCash = closingCash;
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
}
