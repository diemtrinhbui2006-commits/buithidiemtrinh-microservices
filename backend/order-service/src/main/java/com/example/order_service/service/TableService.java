package com.example.order_service.service;

import java.util.List;
import java.util.Optional;

import com.example.order_service.dto.TableRequestDTO;
import com.example.order_service.dto.TableResponseDTO;
import com.example.order_service.entity.DiningTable;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.TableRepository;
import org.springframework.stereotype.Service;

@Service
public class TableService {

	private final TableRepository repository;

	public TableService(TableRepository repository) {
		this.repository = repository;
	}

	public TableResponseDTO toResponse(DiningTable table) {
		return new TableResponseDTO(
			table.getId(),
			table.getTableNumber(),
			table.getName(),
			table.getCapacity(),
			table.getStatus(),
			table.getLocation()
		);
	}

	public List<TableResponseDTO> getAllResponses() {
		return repository.findAll()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public TableResponseDTO getResponseById(Long id) {
		DiningTable table = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với ID: " + id));
		return toResponse(table);
	}

	public TableResponseDTO getResponseByTableNumber(Integer tableNumber) {
		DiningTable table = repository.findByTableNumber(tableNumber)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn số: " + tableNumber));
		return toResponse(table);
	}

	public TableResponseDTO createFromRequest(TableRequestDTO request) {
		if (repository.findByTableNumber(request.tableNumber()).isPresent()) {
			throw new BusinessException("Bàn số " + request.tableNumber() + " đã tồn tại!");
		}
		String status = (request.status() != null && !request.status().isBlank())
			? request.status().trim().toUpperCase()
			: "EMPTY";
		DiningTable table = new DiningTable(
			null,
			request.tableNumber(),
			request.name().trim(),
			request.capacity(),
			status,
			request.location()
		);
		return toResponse(repository.save(table));
	}

	public TableResponseDTO updateFromRequest(Long id, TableRequestDTO request) {
		DiningTable existing = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với ID: " + id));

		Optional<DiningTable> conflict = repository.findByTableNumber(request.tableNumber());
		if (conflict.isPresent() && !conflict.get().getId().equals(id)) {
			throw new BusinessException("Bàn số " + request.tableNumber() + " đã được sử dụng bởi bàn khác!");
		}

		existing.setTableNumber(request.tableNumber());
		existing.setName(request.name().trim());
		existing.setCapacity(request.capacity());
		if (request.status() != null && !request.status().isBlank()) {
			existing.setStatus(request.status().trim().toUpperCase());
		}
		existing.setLocation(request.location());

		return toResponse(repository.save(existing));
	}

	public TableResponseDTO updateStatusResponse(Integer tableNumber, String status) {
		if (status == null || status.isBlank()) {
			throw new BusinessException("Trạng thái bàn không được để trống!");
		}
		DiningTable table = repository.findByTableNumber(tableNumber)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn số: " + tableNumber));
		table.setStatus(status.trim().toUpperCase());
		return toResponse(repository.save(table));
	}

	public void deleteById(Long id) {
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Không tìm thấy bàn với ID: " + id);
		}
		repository.deleteById(id);
	}
}
