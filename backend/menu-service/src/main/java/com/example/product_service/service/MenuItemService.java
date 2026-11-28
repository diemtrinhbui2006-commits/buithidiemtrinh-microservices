package com.example.product_service.service;

import java.util.List;
import java.util.Optional;

import com.example.product_service.entity.MenuItem;
import com.example.product_service.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

@Service
public class MenuItemService {

	private final MenuItemRepository repository;

	public MenuItemService(MenuItemRepository repository) {
		this.repository = repository;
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
