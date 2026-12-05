package com.example.order_service.dto;

public record TableResponseDTO(
	Long id,
	Integer tableNumber,
	String name,
	Integer capacity,
	String status,
	String location
) {}
