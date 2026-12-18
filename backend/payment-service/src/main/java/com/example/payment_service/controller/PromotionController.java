package com.example.payment_service.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.example.payment_service.dto.PromotionRequest;
import com.example.payment_service.entity.Promotion;
import com.example.payment_service.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

	private final PromotionService promotionService;

	public PromotionController(PromotionService promotionService) {
		this.promotionService = promotionService;
	}

	@GetMapping
	public List<Promotion> getAll() {
		return promotionService.getAll();
	}

	@GetMapping("/validate")
	public Map<String, Object> validate(
		@RequestParam String code,
		@RequestParam(defaultValue = "0") BigDecimal subtotal
	) {
		return promotionService.validatePromotion(code, subtotal);
	}

	@PostMapping
	public ResponseEntity<Promotion> create(@Valid @RequestBody PromotionRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(promotionService.create(request));
	}

	@PutMapping("/{id}")
	public Promotion update(@PathVariable Long id, @Valid @RequestBody PromotionRequest request) {
		return promotionService.update(id, request);
	}

	@PatchMapping("/{id}/toggle")
	public Promotion toggle(@PathVariable Long id) {
		return promotionService.toggleActive(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
		promotionService.delete(id);
		return ResponseEntity.ok(Map.of("message", "Đã xóa khuyến mãi ID: " + id));
	}
}
