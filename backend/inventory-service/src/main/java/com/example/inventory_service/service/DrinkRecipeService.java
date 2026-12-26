package com.example.inventory_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.inventory_service.dto.DrinkRecipeDto.*;
import com.example.inventory_service.entity.DrinkRecipe;
import com.example.inventory_service.entity.DrinkRecipeIngredient;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.exception.BusinessException;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.repository.DrinkRecipeRepository;
import com.example.inventory_service.repository.IngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages drink/topping recipes by cup size and computes sugar-adjusted ingredient deductions.
 */
@Service
public class DrinkRecipeService {

	private static final Map<Integer, Integer> SYRUP_30_PERCENT_TABLE = Map.of(
		20, 10,
		30, 10,
		40, 15,
		50, 20,
		60, 20,
		70, 25,
		80, 20,
		90, 30,
		100, 35
	);

	private final DrinkRecipeRepository recipeRepository;
	private final IngredientRepository ingredientRepository;

	public DrinkRecipeService(
		DrinkRecipeRepository recipeRepository,
		IngredientRepository ingredientRepository
	) {
		this.recipeRepository = recipeRepository;
		this.ingredientRepository = ingredientRepository;
	}

	@Transactional(readOnly = true)
	public List<DrinkRecipeResponse> getAll(String q, String size, String group) {
		return recipeRepository.searchRecipes(q, normalizeOptionalSize(size), group)
			.stream()
			.map(this::toResponse)
			.toList();
	}

	@Transactional(readOnly = true)
	public DrinkRecipeResponse getById(Long id) {
		DrinkRecipe recipe = recipeRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công thức có ID = " + id));
		return toResponse(recipe);
	}

	@Transactional(readOnly = true)
	public List<String> getCategoryGroups() {
		return recipeRepository.findAll().stream()
			.map(DrinkRecipe::getCategoryGroup)
			.filter(g -> g != null && !g.isBlank())
			.distinct()
			.sorted()
			.toList();
	}

	@Transactional
	public DrinkRecipeResponse create(DrinkRecipeRequest request) {
		String normalizedSize = normalizeSize(request.size());
		String trimmedName = request.drinkName().trim();
		if (recipeRepository.existsByDrinkNameIgnoreCaseAndSizeIgnoreCase(trimmedName, normalizedSize)) {
			throw new BusinessException("Công thức cho món '" + trimmedName + "' size " + normalizedSize + " đã tồn tại!");
		}
		DrinkRecipe recipe = new DrinkRecipe();
		applyRequest(recipe, request, normalizedSize);
		return toResponse(recipeRepository.save(recipe));
	}

	@Transactional
	public DrinkRecipeResponse update(Long id, DrinkRecipeRequest request) {
		DrinkRecipe recipe = recipeRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công thức có ID = " + id));

		String normalizedSize = normalizeSize(request.size());
		String trimmedName = request.drinkName().trim();
		boolean nameOrSizeChanged = !recipe.getDrinkName().equalsIgnoreCase(trimmedName)
			|| !recipe.getSize().equalsIgnoreCase(normalizedSize);
		if (nameOrSizeChanged && recipeRepository.existsByDrinkNameIgnoreCaseAndSizeIgnoreCase(trimmedName, normalizedSize)) {
			throw new BusinessException("Công thức cho món '" + trimmedName + "' size " + normalizedSize + " đã tồn tại!");
		}

		recipe.clearIngredients();
		applyRequest(recipe, request, normalizedSize);
		return toResponse(recipeRepository.save(recipe));
	}

	@Transactional
	public void delete(Long id) {
		if (!recipeRepository.existsById(id)) {
			throw new ResourceNotFoundException("Không tìm thấy công thức có ID = " + id);
		}
		recipeRepository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public RecipePreviewResponse preview(
		Long recipeId,
		String drinkName,
		String size,
		String sugarLevel,
		Integer quantity
	) {
		int qty = (quantity != null && quantity > 0) ? quantity : 1;
		DrinkRecipe recipe = resolveForPreview(recipeId, drinkName, size);
		String requestedSize = normalizeSize(size != null && !size.isBlank() ? size : recipe.getSize());
		ComputedPlan plan = buildComputedPlan(recipe, requestedSize, sugarLevel, qty);

		return new RecipePreviewResponse(
			recipe.getId(),
			recipe.getDrinkName(),
			recipe.getCategoryGroup(),
			requestedSize,
			recipe.getSize(),
			recipe.getCupVolumeMl(),
			recipe.getSugarRuleType(),
			sugarLevel != null && !sugarLevel.isBlank() ? sugarLevel : recipe.getDefaultSugarLevel(),
			plan.effectiveSugarLevel(),
			qty,
			plan.cupCode(),
			recipe.getNote(),
			plan.lines()
		);
	}

	@Transactional(readOnly = true)
	public Optional<DrinkRecipe> resolveRecipe(Long menuItemId, String drinkName, String requestedSize) {
		String normSize = normalizeSize(requestedSize);
		List<String> candidateSizes = buildCandidateSizes(normSize);

		if (menuItemId != null) {
			for (String candidate : candidateSizes) {
				Optional<DrinkRecipe> found = recipeRepository.findFirstByMenuItemIdAndSizeIgnoreCaseAndActiveTrue(menuItemId, candidate);
				if (found.isPresent()) {
					return found;
				}
			}
		}

		if (drinkName != null && !drinkName.isBlank()) {
			String trimmed = drinkName.trim();
			for (String candidate : candidateSizes) {
				Optional<DrinkRecipe> found = recipeRepository.findFirstByDrinkNameIgnoreCaseAndSizeIgnoreCaseAndActiveTrue(trimmed, candidate);
				if (found.isPresent()) {
					return found;
				}
			}
			List<DrinkRecipe> anySize = recipeRepository.findAllByDrinkNameIgnoreCaseAndActiveTrueOrderByIdAsc(trimmed);
			if (!anySize.isEmpty()) {
				return Optional.of(anySize.get(0));
			}
		}
		return Optional.empty();
	}

	@Transactional(readOnly = true)
	public List<IngredientDeduction> computeDeductions(
		Long menuItemId,
		String drinkName,
		String requestedSize,
		String sugarLevel,
		int quantity
	) {
		Optional<DrinkRecipe> recipeOpt = resolveRecipe(menuItemId, drinkName, requestedSize);
		if (recipeOpt.isEmpty()) {
			return List.of();
		}

		DrinkRecipe recipe = recipeOpt.get();
		String sizeForCup = (requestedSize != null && !requestedSize.isBlank())
			? normalizeSize(requestedSize)
			: recipe.getSize();
		ComputedPlan plan = buildComputedPlan(recipe, sizeForCup, sugarLevel, quantity);

		Map<Long, AggregatedDeduction> aggregated = new LinkedHashMap<>();
		for (AdjustedIngredientLine line : plan.lines()) {
			if (line.totalQuantity().compareTo(BigDecimal.ZERO) <= 0) {
				continue;
			}
			aggregated.compute(line.ingredientId(), (k, existing) -> {
				if (existing == null) {
					return new AggregatedDeduction(line.ingredientId(), line.totalQuantity());
				}
				return new AggregatedDeduction(line.ingredientId(), existing.totalQuantity().add(line.totalQuantity()));
			});
		}

		List<IngredientDeduction> deductions = new ArrayList<>();
		for (AggregatedDeduction agg : aggregated.values()) {
			ingredientRepository.findById(agg.ingredientId()).ifPresent(ing ->
				deductions.add(new IngredientDeduction(
					ing,
					agg.totalQuantity(),
					recipe.getDrinkName() + " (" + sizeForCup + ", Đường " + plan.effectiveSugarLevel() + ")"
				))
			);
		}

		if (plan.cupCode() != null) {
			ingredientRepository.findByCode(plan.cupCode()).ifPresent(cup ->
				deductions.add(new IngredientDeduction(
					cup,
					BigDecimal.valueOf(quantity),
					"Ly " + sizeForCup + " cho món " + recipe.getDrinkName()
				))
			);
		}
		return deductions;
	}

	public String resolveCupCode(String size) {
		String norm = normalizeSize(size);
		return switch (norm) {
			case "ALL" -> null;
			case "XL" -> "ING-CUP-XL";
			case "2XL" -> "ING-CUP-2XL";
			default -> "ING-CUP";
		};
	}

	public String normalizeSize(String size) {
		if (size == null || size.isBlank()) {
			return "L";
		}
		String upper = size.trim().toUpperCase();
		if ("XXL".equals(upper)) {
			return "2XL";
		}
		return upper;
	}

	private String normalizeOptionalSize(String size) {
		if (size == null || size.isBlank()) {
			return null;
		}
		return normalizeSize(size);
	}

	private List<String> buildCandidateSizes(String normSize) {
		if ("ALL".equals(normSize)) {
			return List.of("ALL");
		}
		if ("S".equals(normSize) || "M".equals(normSize)) {
			return List.of(normSize, "L", "ALL", "XL", "2XL");
		}
		if ("XL".equals(normSize)) {
			return List.of("XL", "L", "ALL", "2XL");
		}
		if ("2XL".equals(normSize)) {
			return List.of("2XL", "XL", "L", "ALL");
		}
		return List.of("L", "ALL", "XL", "2XL");
	}

	private DrinkRecipe resolveForPreview(Long recipeId, String drinkName, String size) {
		if (recipeId != null) {
			DrinkRecipe base = recipeRepository.findById(recipeId)
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công thức có ID = " + recipeId));
			if (size == null || size.isBlank() || base.getSize().equalsIgnoreCase(normalizeSize(size))) {
				return base;
			}
			return resolveRecipe(base.getMenuItemId(), base.getDrinkName(), size).orElse(base);
		}
		return resolveRecipe(null, drinkName, size)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công thức cho món '" + drinkName + "'"));
	}

	private ComputedPlan buildComputedPlan(DrinkRecipe recipe, String sizeForCup, String requestedSugarLevel, int quantity) {
		String rule = recipe.getSugarRuleType() != null ? recipe.getSugarRuleType().toUpperCase() : "NONE";
		int sugarPct = parseSugarPercent(requestedSugarLevel, recipe.getDefaultSugarLevel());

		// Milk tea PDF rule: 30% is the minimum sugar level because tea & milk tea are pre-balanced.
		int effectivePct = "TEA_TOP_UP".equals(rule) && sugarPct < 30 ? 30 : sugarPct;
		String effectiveSugarLabel = effectivePct + "%";
		String cupCode = "ALL".equalsIgnoreCase(recipe.getSize()) ? null : resolveCupCode(sizeForCup);

		List<AdjustedIngredientLine> lines = new ArrayList<>();
		BigDecimal qtyMultiplier = BigDecimal.valueOf(quantity);
		int teaTopUpMl = computeTeaTopUpMl(rule, effectivePct);
		boolean hasCotTraLine = false;

		for (DrinkRecipeIngredient line : recipe.getIngredients()) {
			Ingredient ing = line.getIngredient();
			BigDecimal baseQty = line.getQuantity();
			BigDecimal adjusted = adjustLineQuantity(rule, effectivePct, line);

			if (teaTopUpMl > 0 && "TEA".equalsIgnoreCase(line.getRole()) && "ING-COT-LAI".equalsIgnoreCase(ing.getCode())) {
				adjusted = adjusted.add(BigDecimal.valueOf(teaTopUpMl));
				hasCotTraLine = true;
			}

			lines.add(new AdjustedIngredientLine(
				ing.getId(),
				ing.getCode(),
				ing.getName(),
				baseQty,
				adjusted,
				adjusted.multiply(qtyMultiplier).setScale(2, RoundingMode.HALF_UP),
				line.getUnit(),
				line.getRole(),
				line.getSugarSensitive()
			));
		}

		if (teaTopUpMl > 0 && !hasCotTraLine) {
			ingredientRepository.findByCode("ING-COT-LAI").ifPresent(cotTra -> {
				BigDecimal addPerCup = BigDecimal.valueOf(teaTopUpMl);
				lines.add(new AdjustedIngredientLine(
					cotTra.getId(),
					cotTra.getCode(),
					cotTra.getName(),
					BigDecimal.ZERO,
					addPerCup,
					addPerCup.multiply(qtyMultiplier).setScale(2, RoundingMode.HALF_UP),
					cotTra.getUnit(),
					"TEA",
					false
				));
			});
		}

		return new ComputedPlan(effectiveSugarLabel, cupCode, lines);
	}

	private int computeTeaTopUpMl(String rule, int effectivePct) {
		if (!"TEA_TOP_UP".equals(rule) || effectivePct >= 100) {
			return 0;
		}
		if (effectivePct >= 70) {
			return 20;
		}
		if (effectivePct >= 50) {
			return 30;
		}
		return 50;
	}

	private BigDecimal adjustLineQuantity(String rule, int effectivePct, DrinkRecipeIngredient line) {
		BigDecimal base = line.getQuantity();
		if (effectivePct >= 100 || "NONE".equals(rule)) {
			return base;
		}
		if ("TEA_TOP_UP".equals(rule) && "BASE".equalsIgnoreCase(line.getRole())) {
			int reduction = computeTeaTopUpMl(rule, effectivePct);
			return base.subtract(BigDecimal.valueOf(reduction)).max(BigDecimal.ZERO);
		}
		if (!Boolean.TRUE.equals(line.getSugarSensitive())) {
			return base;
		}
		if (effectivePct == 0) {
			return BigDecimal.ZERO;
		}
		if ("TARO_MILK".equals(rule)) {
			return effectivePct <= 50
				? base.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP)
				: scaleByPercent(base, effectivePct);
		}
		if ("SYRUP_REDUCTION".equals(rule)) {
			if ("bum".equalsIgnoreCase(line.getUnit())) {
				return adjustBumSweetener(base, effectivePct);
			}
			return adjustMlSweetener(base, effectivePct);
		}
		return base;
	}

	private BigDecimal adjustBumSweetener(BigDecimal base, int effectivePct) {
		int baseInt = base.intValue();
		if (effectivePct >= 70) {
			return BigDecimal.valueOf(Math.max(1, baseInt - 1));
		}
		if (effectivePct >= 50) {
			return BigDecimal.valueOf(Math.max(1, baseInt - 2));
		}
		return BigDecimal.valueOf(Math.max(1, baseInt - 4));
	}

	private BigDecimal adjustMlSweetener(BigDecimal base, int effectivePct) {
		if (effectivePct >= 70) {
			return scaleByPercent(base, effectivePct);
		}
		if (effectivePct >= 50) {
			return base.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
		}
		int intVal = base.intValue();
		if (base.stripTrailingZeros().scale() <= 0 && SYRUP_30_PERCENT_TABLE.containsKey(intVal)) {
			return BigDecimal.valueOf(SYRUP_30_PERCENT_TABLE.get(intVal));
		}
		return scaleByPercent(base, 35);
	}

	private BigDecimal scaleByPercent(BigDecimal base, int pct) {
		return base.multiply(BigDecimal.valueOf(pct))
			.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
	}

	private int parseSugarPercent(String requested, String fallback) {
		String raw = (requested != null && !requested.isBlank()) ? requested : fallback;
		if (raw == null || raw.isBlank()) {
			return 100;
		}
		String digits = raw.replaceAll("[^0-9]", "");
		if (digits.isEmpty()) {
			return 100;
		}
		int parsed = Integer.parseInt(digits);
		return Math.max(0, Math.min(100, parsed));
	}

	private void applyRequest(DrinkRecipe recipe, DrinkRecipeRequest request, String normalizedSize) {
		recipe.setMenuItemId(request.menuItemId());
		recipe.setDrinkName(request.drinkName().trim());
		recipe.setCategoryGroup(request.categoryGroup().trim());
		recipe.setSize(normalizedSize);
		recipe.setCupVolumeMl(request.cupVolumeMl() != null ? request.cupVolumeMl() : defaultVolumeForSize(normalizedSize));
		recipe.setSugarRuleType(request.sugarRuleType() != null && !request.sugarRuleType().isBlank()
			? request.sugarRuleType().trim().toUpperCase()
			: "NONE");
		recipe.setDefaultSugarLevel(request.defaultSugarLevel() != null && !request.defaultSugarLevel().isBlank()
			? request.defaultSugarLevel().trim()
			: "100%");
		recipe.setNote(request.note());
		recipe.setActive(request.active() != null ? request.active() : true);
		recipe.setUpdatedAt(LocalDateTime.now());

		for (RecipeIngredientLineRequest lineReq : request.ingredients()) {
			Ingredient ingredient = ingredientRepository.findById(lineReq.ingredientId())
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu ID = " + lineReq.ingredientId()));
			recipe.addIngredient(new DrinkRecipeIngredient(
				ingredient,
				lineReq.quantity(),
				ingredient.getUnit(),
				lineReq.role() != null && !lineReq.role().isBlank() ? lineReq.role().trim().toUpperCase() : "BASE",
				Boolean.TRUE.equals(lineReq.sugarSensitive())
			));
		}
	}

	private int defaultVolumeForSize(String size) {
		return switch (size) {
			case "ALL" -> 0;
			case "XL" -> 1000;
			case "2XL" -> 1300;
			default -> 700;
		};
	}

	private DrinkRecipeResponse toResponse(DrinkRecipe recipe) {
		List<RecipeIngredientLineResponse> lineResponses = recipe.getIngredients().stream()
			.map(line -> new RecipeIngredientLineResponse(
				line.getId(),
				line.getIngredient().getId(),
				line.getIngredient().getCode(),
				line.getIngredient().getName(),
				line.getQuantity(),
				line.getUnit(),
				line.getRole(),
				line.getSugarSensitive()
			))
			.toList();

		return new DrinkRecipeResponse(
			recipe.getId(),
			recipe.getMenuItemId(),
			recipe.getDrinkName(),
			recipe.getCategoryGroup(),
			recipe.getSize(),
			recipe.getCupVolumeMl(),
			recipe.getSugarRuleType(),
			recipe.getDefaultSugarLevel(),
			recipe.getNote(),
			recipe.getActive(),
			recipe.getUpdatedAt(),
			lineResponses
		);
	}

	public record IngredientDeduction(Ingredient ingredient, BigDecimal quantity, String detailNote) {}

	private record AggregatedDeduction(Long ingredientId, BigDecimal totalQuantity) {}

	private record ComputedPlan(String effectiveSugarLevel, String cupCode, List<AdjustedIngredientLine> lines) {}
}
