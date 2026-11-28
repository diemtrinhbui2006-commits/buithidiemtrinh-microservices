package com.example.order_service.service;

import java.util.List;
import java.util.Optional;

import com.example.order_service.entity.DiningTable;
import com.example.order_service.repository.TableRepository;
import org.springframework.stereotype.Service;

@Service
public class TableService {

	private final TableRepository repository;

	public TableService(TableRepository repository) {
		this.repository = repository;
	}

	public List<DiningTable> getAll() {
		return repository.findAll();
	}

	public Optional<DiningTable> getById(Long id) {
		return repository.findById(id);
	}

	public Optional<DiningTable> getByTableNumber(Integer tableNumber) {
		return repository.findByTableNumber(tableNumber);
	}

	public List<DiningTable> getByStatus(String status) {
		return repository.findByStatus(status.toUpperCase());
	}

	public DiningTable create(DiningTable table) {
		return repository.save(table);
	}

	public Optional<DiningTable> updateStatus(Integer tableNumber, String status) {
		return repository.findByTableNumber(tableNumber).map(t -> {
			t.setStatus(status.toUpperCase());
			return repository.save(t);
		});
	}
}
