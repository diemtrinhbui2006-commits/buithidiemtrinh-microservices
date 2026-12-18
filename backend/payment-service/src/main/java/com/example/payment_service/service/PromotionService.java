package com.example.payment_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.payment_service.dto.PromotionRequest;
import com.example.payment_service.entity.Promotion;
import com.example.payment_service.exception.BusinessException;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.repository.PromotionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionService {

	private final PromotionRepository promotionRepository;

	public PromotionService(PromotionRepository promotionRepository) {
		this.promotionRepository = promotionRepository;
	}

	public List<Promotion> getAll() {
		return promotionRepository.findAllByOrderByIdDesc();
	}

	public Promotion create(PromotionRequest request) {
		String normalizedCode = request.code().trim().toUpperCase();
		if (promotionRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
			throw new BusinessException("Mã khuyến mãi '" + normalizedCode + "' đã tồn tại!");
		}
		String type = request.discountType().trim().toUpperCase();
		if (!"PERCENT".equals(type) && !"AMOUNT".equals(type)) {
			throw new BusinessException("Loại giảm giá chỉ chấp nhận PERCENT hoặc AMOUNT");
		}
		Promotion promo = new Promotion(
			null,
			normalizedCode,
			request.name().trim(),
			type,
			request.discountValue(),
			request.minimumSpend(),
			request.usageLimit(),
			request.active()
		);
		promo.setStartsAt(request.startsAt());
		promo.setEndsAt(request.endsAt());
		return promotionRepository.save(promo);
	}

	public Promotion update(Long id, PromotionRequest request) {
		Promotion existing = promotionRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi ID: " + id));
		String normalizedCode = request.code().trim().toUpperCase();
		promotionRepository.findByCodeIgnoreCase(normalizedCode)
			.filter(other -> !other.getId().equals(id))
			.ifPresent(other -> {
				throw new BusinessException("Mã khuyến mãi '" + normalizedCode + "' đã thuộc về chương trình khác!");
			});

		String type = request.discountType().trim().toUpperCase();
		if (!"PERCENT".equals(type) && !"AMOUNT".equals(type)) {
			throw new BusinessException("Loại giảm giá chỉ chấp nhận PERCENT hoặc AMOUNT");
		}

		existing.setCode(normalizedCode);
		existing.setName(request.name().trim());
		existing.setDiscountType(type);
		existing.setDiscountValue(request.discountValue());
		existing.setMinimumSpend(request.minimumSpend() != null ? request.minimumSpend() : BigDecimal.ZERO);
		existing.setStartsAt(request.startsAt());
		existing.setEndsAt(request.endsAt());
		existing.setUsageLimit(request.usageLimit());
		if (request.active() != null) {
			existing.setActive(request.active());
		}
		return promotionRepository.save(existing);
	}

	public Promotion toggleActive(Long id) {
		Promotion existing = promotionRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi ID: " + id));
		existing.setActive(!Boolean.TRUE.equals(existing.getActive()));
		return promotionRepository.save(existing);
	}

	public void delete(Long id) {
		Promotion existing = promotionRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi ID: " + id));
		promotionRepository.delete(existing);
	}

	public Map<String, Object> validatePromotion(String code, BigDecimal subtotal) {
		Promotion promo = findValidPromotion(code, subtotal);
		BigDecimal discount = computeDiscount(promo, subtotal);

		Map<String, Object> response = new LinkedHashMap<>();
		response.put("valid", true);
		response.put("code", promo.getCode());
		response.put("name", promo.getName());
		response.put("discountType", promo.getDiscountType());
		response.put("discountValue", promo.getDiscountValue());
		response.put("discountAmount", discount);
		response.put("finalAmount", subtotal.subtract(discount).max(BigDecimal.ZERO));
		return response;
	}

	@Transactional
	public BigDecimal validateAndConsume(String code, BigDecimal subtotal) {
		Promotion promo = findValidPromotion(code, subtotal);
		BigDecimal discount = computeDiscount(promo, subtotal);
		promo.setUsageCount((promo.getUsageCount() != null ? promo.getUsageCount() : 0) + 1);
		promotionRepository.save(promo);
		return discount;
	}

	private Promotion findValidPromotion(String code, BigDecimal subtotal) {
		if (code == null || code.isBlank()) {
			throw new BusinessException("Vui lòng nhập mã khuyến mãi");
		}
		Promotion promo = promotionRepository.findByCodeIgnoreCase(code.trim())
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã khuyến mãi: " + code));

		if (!Boolean.TRUE.equals(promo.getActive())) {
			throw new BusinessException("Mã khuyến mãi '" + promo.getCode() + "' hiện đang tạm khóa");
		}
		LocalDateTime now = LocalDateTime.now();
		if (promo.getStartsAt() != null && now.isBefore(promo.getStartsAt())) {
			throw new BusinessException("Mã khuyến mãi chưa đến thời gian áp dụng");
		}
		if (promo.getEndsAt() != null && now.isAfter(promo.getEndsAt())) {
			throw new BusinessException("Mã khuyến mãi đã hết hạn");
		}
		if (promo.getUsageLimit() != null && promo.getUsageCount() >= promo.getUsageLimit()) {
			throw new BusinessException("Mã khuyến mãi đã hết lượt sử dụng");
		}
		BigDecimal effectiveSubtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
		if (promo.getMinimumSpend() != null && effectiveSubtotal.compareTo(promo.getMinimumSpend()) < 0) {
			throw new BusinessException("Đơn tối thiểu phải từ " + promo.getMinimumSpend().longValue() + " đ để áp dụng mã này");
		}
		return promo;
	}

	private BigDecimal computeDiscount(Promotion promo, BigDecimal subtotal) {
		BigDecimal base = subtotal != null ? subtotal : BigDecimal.ZERO;
		BigDecimal discount;
		if ("PERCENT".equalsIgnoreCase(promo.getDiscountType())) {
			discount = base.multiply(promo.getDiscountValue())
				.divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
		} else {
			discount = promo.getDiscountValue();
		}
		return discount.min(base).max(BigDecimal.ZERO);
	}
}
