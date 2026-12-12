package com.example.product_service.service;

import java.util.List;

import com.example.product_service.dto.MenuItemRequest;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.dto.OrderPlacedEvent;
import com.example.product_service.dto.OrderPlacedItem;
import com.example.product_service.entity.Category;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.entity.ProcessedOrderEvent;
import com.example.product_service.exception.ResourceNotFoundException;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.MenuItemRepository;
import com.example.product_service.repository.ProcessedOrderEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuItemService {

	private static final Logger log = LoggerFactory.getLogger(MenuItemService.class);

	private final MenuItemRepository repository;
	private final CategoryRepository categoryRepository;
	private final ProcessedOrderEventRepository processedOrderEventRepository;

	public MenuItemService(
		MenuItemRepository repository,
		CategoryRepository categoryRepository,
		ProcessedOrderEventRepository processedOrderEventRepository
	) {
		this.repository = repository;
		this.categoryRepository = categoryRepository;
		this.processedOrderEventRepository = processedOrderEventRepository;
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
			item.getCategory() != null ? item.getCategory().getName() : null,
			item.getStockQuantity() != null ? item.getStockQuantity() : 50,
			item.getOrderCount() != null ? item.getOrderCount() : 0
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
		item.setStockQuantity(request.stockQuantity() != null ? request.stockQuantity() : 50);
		item.setOrderCount(0);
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
		if (request.stockQuantity() != null) {
			existing.setStockQuantity(request.stockQuantity());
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

	public Page<MenuItemResponse> filterResponses(
		String name,
		Long categoryId,
		Boolean available,
		int page,
		int size
	) {
		PageRequest pageable = PageRequest.of(
			Math.max(0, page),
			Math.min(Math.max(1, size), 100),
			Sort.by(Sort.Direction.ASC, "id")
		);
		return repository.filterMenuItems(name, categoryId, available, pageable)
			.map(this::toResponse);
	}

	// Lab 04 - Cau D: Xu ly su kien goi mon bat dong bo tu Order Service qua RabbitMQ
	@Transactional
	public void processOrderPlaced(OrderPlacedEvent event) {
		if (event == null || event.orderCode() == null || event.orderCode().isBlank()) {
			throw new IllegalArgumentException("Mã phiếu gọi món (orderCode) trong Message không hợp lệ!");
		}
		if (event.items() == null || event.items().isEmpty()) {
			throw new IllegalArgumentException("Danh sách món trong Message rỗng!");
		}

		// Idempotency check (Lab 05 Cau C.2.f): tranh tru ton kho trung lap neu nhan lai cung 1 Message
		if (processedOrderEventRepository.existsByOrderCode(event.orderCode())) {
			log.info("Đơn {} đã được cập nhật tồn kho trước đó, bỏ qua message trùng lặp.", event.orderCode());
			return;
		}

		for (OrderPlacedItem item : event.items()) {
			if (item == null || item.menuItemId() == null || item.menuItemId() <= 0) {
				throw new IllegalArgumentException("Mã món nước (menuItemId) trong Message phải lớn hơn 0!");
			}
			if (item.quantity() == null || item.quantity() <= 0) {
				throw new IllegalArgumentException("Số lượng món phải lớn hơn 0 (menuItemId=" + item.menuItemId() + ")!");
			}

			MenuItem menuItem = repository.findById(item.menuItemId())
				.orElseThrow(() -> new IllegalArgumentException("Món nước ID=" + item.menuItemId() + " không tồn tại trong Menu DB!"));

			int currentStock = menuItem.getStockQuantity() != null ? menuItem.getStockQuantity() : 50;
			int remaining = Math.max(0, currentStock - item.quantity());
			int currentCount = menuItem.getOrderCount() != null ? menuItem.getOrderCount() : 0;

			menuItem.setStockQuantity(remaining);
			menuItem.setOrderCount(currentCount + item.quantity());
			if (remaining == 0) {
				menuItem.setIsAvailable(false);
			}
			repository.save(menuItem);

			System.out.println("  -> Đã cập nhật món [" + menuItem.getName()
				+ "]: tồn kho " + currentStock + " -> " + remaining
				+ ", lượt gọi = " + menuItem.getOrderCount());
		}

		processedOrderEventRepository.save(new ProcessedOrderEvent(event.orderCode()));
	}
}
