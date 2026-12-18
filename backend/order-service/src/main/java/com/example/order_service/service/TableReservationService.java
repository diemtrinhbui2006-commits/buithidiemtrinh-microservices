package com.example.order_service.service;

import java.util.List;

import com.example.order_service.dto.TableReservationRequest;
import com.example.order_service.entity.DiningTable;
import com.example.order_service.entity.TableReservation;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.TableRepository;
import com.example.order_service.repository.TableReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TableReservationService {

	private final TableReservationRepository reservationRepository;
	private final TableRepository tableRepository;

	public TableReservationService(
		TableReservationRepository reservationRepository,
		TableRepository tableRepository
	) {
		this.reservationRepository = reservationRepository;
		this.tableRepository = tableRepository;
	}

	public List<TableReservation> getAll() {
		return reservationRepository.findAllByOrderByReservedAtAsc();
	}

	@Transactional
	public TableReservation create(TableReservationRequest request) {
		DiningTable table = tableRepository.findByTableNumber(request.tableNumber())
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn số: " + request.tableNumber()));

		if ("EMPTY".equalsIgnoreCase(table.getStatus())) {
			table.setStatus("RESERVED");
			tableRepository.save(table);
		}

		TableReservation reservation = new TableReservation(
			null,
			table.getTableNumber(),
			table.getName(),
			request.customerName().trim(),
			request.customerPhone(),
			request.partySize(),
			request.reservedAt(),
			"BOOKED",
			request.note()
		);
		return reservationRepository.save(reservation);
	}

	@Transactional
	public TableReservation markSeated(Long id) {
		TableReservation reservation = reservationRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch đặt bàn ID: " + id));
		if (!"BOOKED".equalsIgnoreCase(reservation.getStatus())) {
			throw new BusinessException("Chỉ có thể nhận bàn cho lịch đặt ở trạng thái BOOKED");
		}
		reservation.setStatus("SEATED");
		tableRepository.findByTableNumber(reservation.getTableNumber()).ifPresent(table -> {
			table.setStatus("OCCUPIED");
			tableRepository.save(table);
		});
		return reservationRepository.save(reservation);
	}

	@Transactional
	public TableReservation cancel(Long id) {
		TableReservation reservation = reservationRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch đặt bàn ID: " + id));
		if ("CANCELLED".equalsIgnoreCase(reservation.getStatus())) {
			return reservation;
		}
		reservation.setStatus("CANCELLED");
		TableReservation saved = reservationRepository.save(reservation);

		boolean stillHasBooking = reservationRepository
			.existsByTableNumberAndStatus(reservation.getTableNumber(), "BOOKED");
		if (!stillHasBooking) {
			tableRepository.findByTableNumber(reservation.getTableNumber()).ifPresent(table -> {
				if ("RESERVED".equalsIgnoreCase(table.getStatus())) {
					table.setStatus("EMPTY");
					tableRepository.save(table);
				}
			});
		}
		return saved;
	}

	public void delete(Long id) {
		TableReservation reservation = reservationRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch đặt bàn ID: " + id));
		reservationRepository.delete(reservation);
	}
}
