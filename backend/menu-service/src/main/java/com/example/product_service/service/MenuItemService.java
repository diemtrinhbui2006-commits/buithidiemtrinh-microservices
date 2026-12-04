package com.example.product_service.service;

import java.util.List;
import java.util.Optional;

import com.example.product_service.dto.MenuItemRequest;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.exception.ResourceNotFoundException;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

@Service
public class MenuItemService {

	private final MenuItemRepository repository;
	private final CategoryRepository categoryRepository;

	public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository) {
		this.repository = repository;
		this.categoryRepository = categoryRepository;
	}

	public MenuItemResponse toResponse(MenuItem item) {
		return new MenuItemResponse(
			item.getId(),
			item.getName(),
			item.getDescription(),
			item.getPrice(),
			item.getIsAvailable(),
			item.getCategory() != null ? item.getCategory().getId() : null
		);
	}

	public List<MenuItemResponse> getAllResponses() {
		return repository.findAll()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public MenuItemResponse getResponseById(Long id) {
		MenuItem item = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món nước: " + id));
		return toResponse(item);
	}

	public List<MenuItem> getAll() {
		return repository.findAll();
	}

	public Optional<MenuItem> getById(Long id) {
		return repository.findById(id);
	}

	public MenuItem create(MenuItem menuItem) {
		return repository.save(menuItem);
	}

	public Optional<MenuItem> update(Long id, MenuItem updated) {
		return repository.findById(id).map(existing -> {
			existing.setName(updated.getName());
			existing.setDescription(updated.getDescription());
			existing.setPrice(updated.getPrice());
			existing.setIsAvailable(updated.getIsAvailable());
			existing.setImageUrl(updated.getImageUrl());
			if (updated.getCategory() != null) {
				existing.setCategory(updated.getCategory());
			}
			return repository.save(existing);
		});
	}

	public boolean delete(Long id) {
		if (repository.existsById(id)) {
			repository.deleteById(id);
			return true;
		}
		return false;
	}

	public List<MenuItem> searchByName(String name) {
		return repository.findByNameContainingIgnoreCase(name);
	}

	public List<MenuItem> getByCategory(Long categoryId) {
		return repository.findByCategoryId(categoryId);
	}
}
