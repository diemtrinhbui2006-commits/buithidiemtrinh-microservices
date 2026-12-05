package com.example.order_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "tables")
public class DiningTable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "Số bàn không được để trống")
	@Column(name = "table_number", nullable = false, unique = true)
	private Integer tableNumber;

	@Column(columnDefinition = "NVARCHAR(50)")
	private String name;

	@Min(value = 1, message = "Số chỗ ngồi phải từ 1 trở lên")
	private Integer capacity = 4;

	@Column(length = 30, nullable = false)
	private String status = "EMPTY"; // EMPTY (Ban trong), OCCUPIED (Co khach), RESERVED (Da dat)

	@Column(columnDefinition = "NVARCHAR(100)")
	private String location; // Tang 1, Tang 2, San vuon

	public DiningTable() {
	}

	public DiningTable(Long id, Integer tableNumber, String name, Integer capacity, String status, String location) {
		this.id = id;
		this.tableNumber = tableNumber;
		this.name = name;
		this.capacity = capacity;
		this.status = status;
		this.location = location;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getCapacity() {
		return capacity;
	}

	public void setCapacity(Integer capacity) {
		this.capacity = capacity;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}
}
