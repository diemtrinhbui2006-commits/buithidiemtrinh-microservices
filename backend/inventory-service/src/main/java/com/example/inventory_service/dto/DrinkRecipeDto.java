package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public final class DrinkRecipeDto {
	private DrinkRecipeDto() {}

	public record RecipeIngredientLineRequest(
		@NotNull(message = "Vui lòng chọn nguyên liệu")
		Long ingredientId,
		@NotNull(message = "Số lượng định lượng không được để trống")
		@DecimalMin(value = "0.01", message = "Số lượng định lượng phải > 0")
		BigDecimal quantity,
		String role,
		Boolean sugarSensitive
	) {}

	public record DrinkRecipeRequest(
		Long menuItemId,
		@NotBlank(message = "Tên món không được để trống")
		String drinkName,
		@NotBlank(message = "Nhóm công thức không được để trống")
		String categoryGroup,
		@NotBlank(message = "Size không được để trống")
		String size,
		Integer cupVolumeMl,
		String sugarRuleType,
		String defaultSugarLevel,
		String note,
		Boolean active,
		@NotEmpty(message = "Công thức phải có ít nhất 1 nguyên liệu")
		List<@Valid RecipeIngredientLineRequest> ingredients
	) {}

	public record RecipeIngredientLineResponse(
		Long id,
		Long ingredientId,
		String ingredientCode,
		String ingredientName,
		BigDecimal quantity,
		String unit,
		String role,
		Boolean sugarSensitive
	) {}

	public record DrinkRecipeResponse(
		Long id,
		Long menuItemId,
		String drinkName,
		String categoryGroup,
		String size,
		Integer cupVolumeMl,
		String sugarRuleType,
		String defaultSugarLevel,
		String note,
		Boolean active,
		LocalDateTime updatedAt,
		List<RecipeIngredientLineResponse> ingredients
	) {}

	public record AdjustedIngredientLine(
		Long ingredientId,
		String ingredientCode,
		String ingredientName,
		BigDecimal baseQuantity,
		BigDecimal adjustedQuantity,
		BigDecimal totalQuantity,
		String unit,
		String role,
		Boolean sugarSensitive
	) {}

	public record RecipePreviewResponse(
		Long recipeId,
		String drinkName,
		String categoryGroup,
		String requestedSize,
		String resolvedSize,
		Integer cupVolumeMl,
		String sugarRuleType,
		String requestedSugarLevel,
		String effectiveSugarLevel,
		Integer quantity,
		String cupCode,
		String note,
		List<AdjustedIngredientLine> ingredients
	) {}
}
