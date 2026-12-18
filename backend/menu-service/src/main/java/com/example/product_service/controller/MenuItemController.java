package com.example.product_service.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.example.product_service.dto.MenuItemRequest;
import com.example.product_service.dto.MenuItemResponse;
import com.example.product_service.dto.SystemAlertEvent;
import com.example.product_service.messaging.MenuAlertScheduler;
import com.example.product_service.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

	private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png", "webp", "gif");

	private final MenuItemService service;
	private final MenuAlertScheduler alertScheduler;

	public MenuItemController(MenuItemService service, MenuAlertScheduler alertScheduler) {
		this.service = service;
		this.alertScheduler = alertScheduler;
	}

	@GetMapping
	public ResponseEntity<List<MenuItemResponse>> getAll() {
		return ResponseEntity.ok(service.getAllResponses());
	}

	@GetMapping("/{id}")
	public ResponseEntity<MenuItemResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getResponseById(id));
	}

	@PostMapping
	public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromRequest(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<MenuItemResponse> update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
		return ResponseEntity.ok(service.updateFromRequest(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	public ResponseEntity<List<MenuItemResponse>> searchByName(@RequestParam String name) {
		return ResponseEntity.ok(service.searchResponsesByName(name));
	}

	@GetMapping("/category/{categoryId}")
	public ResponseEntity<List<MenuItemResponse>> getByCategory(@PathVariable Long categoryId) {
		return ResponseEntity.ok(service.getResponsesByCategory(categoryId));
	}

	@GetMapping("/filter")
	public ResponseEntity<Page<MenuItemResponse>> filterAndPage(
		@RequestParam(required = false) String name,
		@RequestParam(required = false) Long categoryId,
		@RequestParam(required = false) Boolean available,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "10") int size
	) {
		return ResponseEntity.ok(service.filterResponses(name, categoryId, available, page, size));
	}

	@PostMapping("/check-alerts")
	public ResponseEntity<SystemAlertEvent> triggerAlertCheck() {
		return ResponseEntity.ok(alertScheduler.checkAndPublishLowStockAlerts());
	}

	@PostMapping("/upload-image")
	public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file)
		throws IOException {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Vui lòng chọn file hình ảnh để tải lên!");
		}

		String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
		String normalizedExt = ext != null ? ext.trim().toLowerCase() : "";
		if (!ALLOWED_IMAGE_EXT.contains(normalizedExt)) {
			throw new IllegalArgumentException("Chỉ hỗ trợ ảnh định dạng: jpg, jpeg, png, webp, gif!");
		}

		Path uploadDir = Path.of("uploads", "menu").toAbsolutePath().normalize();
		Files.createDirectories(uploadDir);

		String filename = "menu-" + UUID.randomUUID().toString().substring(0, 12) + "." + normalizedExt;
		Path target = uploadDir.resolve(filename);
		Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

		String imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
			.path("/uploads/menu/")
			.path(filename)
			.toUriString();

		return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
	}
}
