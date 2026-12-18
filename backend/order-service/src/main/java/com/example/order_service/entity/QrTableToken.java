package com.example.order_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "qr_table_tokens")
public class QrTableToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "table_number", nullable = false, unique = true)
	private Integer tableNumber;

	@Column(nullable = false, unique = true, length = 80)
	private String token;

	@Column(nullable = false)
	private Boolean active = true;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public QrTableToken() {
	}

	public QrTableToken(Long id, Integer tableNumber, String token, Boolean active) {
		this.id = id;
		this.tableNumber = tableNumber;
		this.token = token;
		this.active = active != null ? active : true;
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

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
