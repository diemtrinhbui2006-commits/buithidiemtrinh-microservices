package com.example.inventory_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.inventory_service.client.MenuClient;
import com.example.inventory_service.dto.IngredientRequest;
import com.example.inventory_service.dto.IngredientResponse;
import com.example.inventory_service.dto.InventoryTransactionResponse;
import com.example.inventory_service.dto.MenuItemSummaryResponse;
import com.example.inventory_service.dto.OrderPlacedEvent;
import com.example.inventory_service.dto.OrderPlacedItem;
import com.example.inventory_service.dto.StockMovementRequest;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.exception.BusinessException;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IngredientService {

	private static final Logger log = LoggerFactory.getLogger(IngredientService.class);

	private final IngredientRepository ingredientRepository;
	private final InventoryTransactionRepository transactionRepository;
	private final MenuClient menuClient;

	public IngredientService(
		IngredientRepository ingredientRepository,
		InventoryTransactionRepository transactionRepository,
		MenuClient menuClient
	) {
		this.ingredientRepository = ingredientRepository;
		this.transactionRepository = transactionRepository;
		this.menuClient = menuClient;
	}

	public IngredientResponse toResponse(Ingredient item) {
		boolean lowStock = item.getCurrentStock().compareTo(item.getMinThreshold()) <= 0;
		return new IngredientResponse(
			item.getId(),
			item.getCode(),
			item.getName(),
			item.getUnit(),
			item.getCurrentStock(),
			item.getMinThreshold(),
			item.getUnitCost(),
			item.getActive(),
			lowStock,
			item.getUpdatedAt()
		);
	}

	public InventoryTransactionResponse toTransactionResponse(InventoryTransaction tx) {
		return new InventoryTransactionResponse(
			tx.getId(),
			tx.getIngredient().getId(),
			tx.getIngredient().getCode(),
			tx.getIngredient().getName(),
			tx.getTransactionType(),
			tx.getQuantity(),
			tx.getReferenceCode(),
			tx.getNote(),
			tx.getCreatedAt()
		);
	}

	public List<IngredientResponse> getAll() {
		return ingredientRepository.findAll().stream().map(this::toResponse).toList();
	}

	public IngredientResponse getById(Long id) {
		Ingredient item = ingredientRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với ID: " + id));
		return toResponse(item);
	}

	public List<IngredientResponse> searchByName(String name) {
		return ingredientRepository.findByNameContainingIgnoreCase(name)
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public List<IngredientResponse> getLowStockIngredients() {
		return ingredientRepository.findLowStockIngredients()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	public Page<IngredientResponse> filterAndPage(
		String name,
		Boolean active,
		Boolean lowStock,
		int page,
		int size
	) {
		PageRequest pageable = PageRequest.of(
			Math.max(0, page),
			Math.min(Math.max(1, size), 100),
			Sort.by(Sort.Direction.ASC, "id")
		);
		return ingredientRepository.filterIngredients(name, active, lowStock, pageable)
			.map(this::toResponse);
	}

	public List<InventoryTransactionResponse> getRecentTransactions() {
		return transactionRepository.findTop50ByOrderByCreatedAtDesc()
			.stream()
			.map(this::toTransactionResponse)
			.toList();
	}

	public MenuItemSummaryResponse getMenuItemFromMenuService(Long menuItemId) {
		return menuClient.getMenuItemById(menuItemId);
	}

	@Transactional
	public IngredientResponse create(IngredientRequest request) {
		String normalizedCode = request.code().trim().toUpperCase();
		if (ingredientRepository.findByCode(normalizedCode).isPresent()) {
			throw new BusinessException("Mã nguyên liệu '" + normalizedCode + "' đã tồn tại!");
		}

		Ingredient item = new Ingredient(
			null,
			normalizedCode,
			request.name().trim(),
			request.unit().trim(),
			request.currentStock(),
			request.minThreshold(),
			request.unitCost(),
			request.active() != null ? request.active() : true
		);
		Ingredient saved = ingredientRepository.save(item);

		if (saved.getCurrentStock().compareTo(BigDecimal.ZERO) > 0) {
			transactionRepository.save(new InventoryTransaction(
				null,
				saved,
				"IMPORT",
				saved.getCurrentStock(),
				"INIT-" + saved.getCode(),
				"Khởi tạo tồn kho ban đầu"
			));
		}

		return toResponse(saved);
	}

	@Transactional
	public IngredientResponse update(Long id, IngredientRequest request) {
		Ingredient existing = ingredientRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với ID: " + id));

		String normalizedCode = request.code().trim().toUpperCase();
		ingredientRepository.findByCode(normalizedCode).ifPresent(other -> {
			if (!other.getId().equals(id)) {
				throw new BusinessException("Mã nguyên liệu '" + normalizedCode + "' đã thuộc về nguyên liệu khác!");
			}
		});

		existing.setCode(normalizedCode);
		existing.setName(request.name().trim());
		existing.setUnit(request.unit().trim());
		existing.setCurrentStock(request.currentStock());
		existing.setMinThreshold(request.minThreshold());
		existing.setUnitCost(request.unitCost());
		if (request.active() != null) {
			existing.setActive(request.active());
		}
		existing.setUpdatedAt(LocalDateTime.now());

		return toResponse(ingredientRepository.save(existing));
	}

	@Transactional
	public IngredientResponse adjustStock(Long id, StockMovementRequest request) {
		Ingredient ingredient = ingredientRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với ID: " + id));

		String type = request.transactionType().trim().toUpperCase();
		BigDecimal qty = request.quantity();
		BigDecimal newStock;

		if ("IMPORT".equals(type)) {
			newStock = ingredient.getCurrentStock().add(qty);
		} else if ("EXPORT".equals(type)) {
			if (ingredient.getCurrentStock().compareTo(qty) < 0) {
				throw new BusinessException(
					"Nguyên liệu '" + ingredient.getName() + "' chỉ còn " + ingredient.getCurrentStock() + " " + ingredient.getUnit()
				);
			}
			newStock = ingredient.getCurrentStock().subtract(qty);
		} else {
			throw new BusinessException("Loại giao dịch không hợp lệ (chỉ hỗ trợ IMPORT hoặc EXPORT)");
		}

		ingredient.setCurrentStock(newStock);
		ingredient.setUpdatedAt(LocalDateTime.now());
		Ingredient saved = ingredientRepository.save(ingredient);

		transactionRepository.save(new InventoryTransaction(
			null,
			saved,
			type,
			qty,
			request.referenceCode(),
			request.note()
		));

		return toResponse(saved);
	}

	@Transactional
	public void deleteById(Long id) {
		if (!ingredientRepository.existsById(id)) {
			throw new ResourceNotFoundException("Không tìm thấy nguyên liệu với ID: " + id);
		}
		ingredientRepository.deleteById(id);
	}

	// RabbitMQ Consumer: Tru bao bi / nguyen lieu co ban theo don dat mon (Idempotent theo orderCode)
	@Transactional
	public void processOrderPlaced(OrderPlacedEvent event) {
		if (event == null || event.orderCode() == null || event.orderCode().isBlank()) {
			throw new IllegalArgumentException("Mã đơn hàng (orderCode) trong Message không hợp lệ!");
		}
		if (event.items() == null || event.items().isEmpty()) {
			throw new IllegalArgumentException("Danh sách món trong Message rỗng!");
		}

		// Idempotency check (Lab 05 Cau C.2.f): tranh tru kho trung lap neu RabbitMQ gui lai message
		if (transactionRepository.existsByReferenceCodeAndTransactionType(event.orderCode(), "DEDUCT_ORDER")) {
			log.info("Đơn {} đã được trừ kho nguyên liệu trước đó, bỏ qua message trùng lặp.", event.orderCode());
			return;
		}

		int totalCups = 0;
		for (OrderPlacedItem item : event.items()) {
			if (item == null || item.menuItemId() == null || item.menuItemId() <= 0) {
				throw new IllegalArgumentException("Mã món nước (menuItemId) trong Message phải > 0!");
			}
			if (item.quantity() == null || item.quantity() <= 0) {
				throw new IllegalArgumentException("Số lượng món phải > 0!");
			}
			totalCups += item.quantity();
		}

		// Tru ly nhua / bao bi tieu hao (1 ly / 1 mon) neu co ma ING-CUP trong kho
		final int cupsToDeduct = totalCups;
		ingredientRepository.findByCode("ING-CUP").ifPresent(cup -> {
			BigDecimal qty = BigDecimal.valueOf(cupsToDeduct);
			BigDecimal remaining = cup.getCurrentStock().subtract(qty).max(BigDecimal.ZERO);
			cup.setCurrentStock(remaining);
			cup.setUpdatedAt(LocalDateTime.now());
			ingredientRepository.save(cup);

			transactionRepository.save(new InventoryTransaction(
				null,
				cup,
				"DEDUCT_ORDER",
				qty,
				event.orderCode(),
				"Xuất kho tự động theo đơn " + event.orderCode()
			));
			log.info("Đã trừ {} {} [{}] cho đơn {}. Tồn kho còn: {}",
				qty, cup.getUnit(), cup.getName(), event.orderCode(), remaining);
		});
	}
}
