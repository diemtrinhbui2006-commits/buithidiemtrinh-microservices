package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.TableReservationRequest;
import com.example.order_service.entity.TableReservation;
import com.example.order_service.service.TableReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class TableReservationController {

	private final TableReservationService reservationService;

	public TableReservationController(TableReservationService reservationService) {
		this.reservationService = reservationService;
	}

	@GetMapping
	public List<TableReservation> getAll() {
		return reservationService.getAll();
	}

	@PostMapping
	public ResponseEntity<TableReservation> create(@Valid @RequestBody TableReservationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(request));
	}

	@PutMapping("/{id}/seat")
	public TableReservation markSeated(@PathVariable Long id) {
		return reservationService.markSeated(id);
	}

	@PutMapping("/{id}/cancel")
	public TableReservation cancel(@PathVariable Long id) {
		return reservationService.cancel(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
		reservationService.delete(id);
		return ResponseEntity.ok(Map.of("message", "Đã xóa lịch đặt bàn ID: " + id));
	}
}
