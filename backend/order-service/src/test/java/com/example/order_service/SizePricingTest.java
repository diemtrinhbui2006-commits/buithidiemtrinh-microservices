package com.example.order_service;

import java.math.BigDecimal;

import com.example.order_service.service.SizePricingHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SizePricingTest {

	@Test
	void drinkPriceScalesByCupSize() {
		BigDecimal baseL = new BigDecimal("32000");
		assertEquals(new BigDecimal("27000"), SizePricingHelper.resolveUnitPrice(baseL, "S", "Trà Sữa Quá Đậm Trà"));
		assertEquals(new BigDecimal("28000"), SizePricingHelper.resolveUnitPrice(baseL, "M", "Trà Sữa Quá Đậm Trà"));
		assertEquals(new BigDecimal("32000"), SizePricingHelper.resolveUnitPrice(baseL, "L", "Trà Sữa Quá Đậm Trà"));
		assertEquals(new BigDecimal("40000"), SizePricingHelper.resolveUnitPrice(baseL, "XL", "Trà Sữa Quá Đậm Trà"));
		assertEquals(new BigDecimal("47000"), SizePricingHelper.resolveUnitPrice(baseL, "2XL", "Trà Sữa Quá Đậm Trà"));
		assertEquals(new BigDecimal("47000"), SizePricingHelper.resolveUnitPrice(baseL, "XXL", "Trà Sữa Quá Đậm Trà"));
	}

	@Test
	void toppingKeepsUniformPriceAcrossSizes() {
		BigDecimal toppingPrice = new BigDecimal("10000");
		assertEquals(toppingPrice, SizePricingHelper.resolveUnitPrice(toppingPrice, "M", "Topping"));
		assertEquals(toppingPrice, SizePricingHelper.resolveUnitPrice(toppingPrice, "L", "Topping"));
		assertEquals(toppingPrice, SizePricingHelper.resolveUnitPrice(toppingPrice, "XL", "Topping"));
		assertEquals(toppingPrice, SizePricingHelper.resolveUnitPrice(toppingPrice, "2XL", "Topping"));
	}
}
