package com.example.product_service.service;

import java.util.List;
import java.util.Optional;

import com.example.product_service.dto.CategoryRequest;
import com.example.product_service.dto.CategoryResponse;
import com.example.product_service.entity.Category;
import com.example.product_service.exception.ResourceNotFoundException;
import com.example.product_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

	private final CategoryRepository repository;

	public CategoryService(CategoryRepository repository) {
		this.repository = repository;
	}

	public CategoryResponse toResponse(Category category) {
		return new CategoryResponse(
			category.getId(),
			category.getName(),
			category.getDescription()
		);
	}

	public List<CategoryResponse> getAllResponses() {
		return repository.findAll()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public CategoryResponse getResponseById(Long id) {
		Category category = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + id));
		return toResponse(category);
	}

	public CategoryResponse createFromRequest(CategoryRequest request) {
		Category category = new Category(null, request.name().trim(), request.description());
		return toResponse(repository.save(category));
	}

	public CategoryResponse updateFromRequest(Long id, CategoryRequest request) {
		Category existing = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục: " + id));
		existing.setName(request.name().trim());
		existing.setDescription(request.description());
		return toResponse(repository.save(existing));
	}

	public void deleteById(Long id) {
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Không tìm thấy danh mục: " + id);
		}
		repository.deleteById(id);
	}

	// Giu tuong thich noi bo
	public List<Category> getAll() {
		return repository.findAll();
	}

	public Optional<Category> getById(Long id) {
		return repository.findById(id);
	}
}
