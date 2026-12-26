package com.example.order_service.service;

import java.math.BigDecimal;

/**
 * Resolves cup-size unit prices relative to the standard Size L (700ml) base price.
 * Toppings keep uniform pricing across all cup sizes per the shop formula guide.
 */
public final class SizePricingHelper {

	private static final BigDecimal MIN_SMALL_PRICE = new BigDecimal("10000");
	private static final BigDecimal DELTA_S = new BigDecimal("-5000");
	private static final BigDecimal DELTA_M = new BigDecimal("-4000");
	private static final BigDecimal DELTA_XL = new BigDecimal("8000");
	private static final BigDecimal DELTA_2XL = new BigDecimal("15000");

	private SizePricingHelper() {
	}

	public static BigDecimal resolveUnitPrice(BigDecimal basePrice, String size, String categoryName) {
		BigDecimal base = basePrice != null ? basePrice : BigDecimal.ZERO;
		if (base.compareTo(BigDecimal.ZERO) <= 0 || isTopping(categoryName)) {
			return base;
		}
		String normSize = size != null ? size.trim().toUpperCase() : "L";
		if ("ALL".equals(normSize) || "L".equals(normSize)) {
			return base;
		}
		BigDecimal delta = switch (normSize) {
			case "S" -> DELTA_S;
			case "M" -> DELTA_M;
			case "XL" -> DELTA_XL;
			case "2XL", "XXL" -> DELTA_2XL;
			default -> BigDecimal.ZERO;
		};
		BigDecimal adjusted = base.add(delta);
		if (delta.compareTo(BigDecimal.ZERO) < 0 && base.compareTo(MIN_SMALL_PRICE) >= 0) {
			return adjusted.max(MIN_SMALL_PRICE);
		}
		return adjusted.max(BigDecimal.ZERO);
	}

	public static boolean isTopping(String categoryName) {
		return categoryName != null && categoryName.toLowerCase().contains("topping");
	}
}
