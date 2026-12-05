package com.example.product_service.service;

import java.util.List;
import java.util.Optional;

import com.example.product_service.dto.MenuItemRequest;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.entity.Category;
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
			item.getImageUrl(),
			item.getCategory() != null ? item.getCategory().getId() : null,
			item.getCategory() != null ? item.getCategory().getName() : null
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

	public MenuItemResponse createFromRequest(MenuItemRequest request) {
		Category category = categoryRepository.findById(request.categoryId())
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + request.categoryId()));

		MenuItem item = new MenuItem(
			null,
			request.name().trim(),
			request.description(),
			request.price(),
			request.isAvailable() != null ? request.isAvailable() : true,
			request.imageUrl(),
			category
		);
		return toResponse(repository.save(item));
	}

	public MenuItemResponse updateFromRequest(Long id, MenuItemRequest request) {
		MenuItem existing = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món nước: " + id));
		Category category = categoryRepository.findById(request.categoryId())
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + request.categoryId()));

		existing.setName(request.name().trim());
		existing.setDescription(request.description());
		existing.setPrice(request.price());
		if (request.isAvailable() != null) {
			existing.setIsAvailable(request.isAvailable());
		}
		existing.setImageUrl(request.imageUrl());
		existing.setCategory(category);

		return toResponse(repository.save(existing));
	}

	public void deleteById(Long id) {
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Không tìm thấy món nước: " + id);
		}
		repository.deleteById(id);
	}

	public List<MenuItemResponse> searchResponsesByName(String name) {
		return repository.findByNameContainingIgnoreCase(name)
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public List<MenuItemResponse> getResponsesByCategory(Long categoryId) {
		return repository.findByCategoryId(categoryId)
			.stream()
			.map(this::toResponse)
			.toList();
	}

	// Giu tuong thich noi bo
	public List<MenuItem> getAll() {
		return repository.findAll();
	}

	public Optional<MenuItem> getById(Long id) {
		return repository.findById(id);
	}
}
