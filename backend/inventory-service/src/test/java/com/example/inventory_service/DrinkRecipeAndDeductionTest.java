package com.example.inventory_service;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.inventory_service.dto.DrinkRecipeDto.RecipePreviewResponse;
import com.example.inventory_service.dto.OrderPlacedEvent;
import com.example.inventory_service.dto.OrderPlacedItem;
import com.example.inventory_service.entity.DrinkRecipe;
import com.example.inventory_service.entity.DrinkRecipeIngredient;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.repository.DrinkRecipeRepository;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import com.example.inventory_service.service.DrinkRecipeService;
import com.example.inventory_service.service.IngredientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrinkRecipeAndDeductionTest {

	private Map<Long, DrinkRecipe> recipeStore;
	private Map<Long, Ingredient> ingredientStore;
	private List<InventoryTransaction> txStore;

	private DrinkRecipeService recipeService;
	private IngredientService ingredientService;

	private Ingredient tsLai;
	private Ingredient cotLai;
	private Ingredient sugarWater;
	private Ingredient sugarBum;
	private Ingredient cupXl;
	private Ingredient cupL;

	@BeforeEach
	void setUp() {
		recipeStore = new LinkedHashMap<>();
		ingredientStore = new LinkedHashMap<>();
		txStore = new ArrayList<>();

		tsLai = new Ingredient(1L, "ING-TS-LAI", "Trà sữa Lài", "ml", new BigDecimal("5000"), new BigDecimal("500"), new BigDecimal("45"), true);
		cotLai = new Ingredient(2L, "ING-COT-LAI", "Cốt Trà Lài", "ml", new BigDecimal("5000"), new BigDecimal("500"), new BigDecimal("25"), true);
		sugarWater = new Ingredient(3L, "ING-SUGAR-WATER", "Đường nước", "ml", new BigDecimal("3000"), new BigDecimal("300"), new BigDecimal("30"), true);
		sugarBum = new Ingredient(4L, "ING-SUGAR-BUM", "Đường pha Latte", "bum", new BigDecimal("200"), new BigDecimal("30"), new BigDecimal("300"), true);
		cupXl = new Ingredient(5L, "ING-CUP-XL", "Ly XL 1000ml", "ly", new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("1200"), true);
		cupL = new Ingredient(6L, "ING-CUP", "Ly L 700ml", "ly", new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("900"), true);

		for (Ingredient ing : List.of(tsLai, cotLai, sugarWater, sugarBum, cupXl, cupL)) {
			ingredientStore.put(ing.getId(), ing);
		}

		DrinkRecipeRepository recipeRepo = createRecipeRepoProxy();
		IngredientRepository ingredientRepo = createIngredientRepoProxy();
		InventoryTransactionRepository txRepo = createTxRepoProxy();

		recipeService = new DrinkRecipeService(recipeRepo, ingredientRepo);
		ingredientService = new IngredientService(ingredientRepo, txRepo, null, recipeService);
	}

	@Test
	void teaTopUpSugarRulesRespectMin30PercentAndAddCotTra() {
		DrinkRecipe recipe = new DrinkRecipe();
		recipe.setId(10L);
		recipe.setDrinkName("Trà Sữa Lài Lục Bảo");
		recipe.setCategoryGroup("Trà sữa đậm trà");
		recipe.setSize("XL");
		recipe.setCupVolumeMl(1000);
		recipe.setSugarRuleType("TEA_TOP_UP");
		recipe.setDefaultSugarLevel("100%");
		recipe.addIngredient(new DrinkRecipeIngredient(tsLai, new BigDecimal("300"), "ml", "BASE", false));
		recipeStore.put(recipe.getId(), recipe);

		RecipePreviewResponse p50 = recipeService.preview(10L, null, "XL", "50%", 2);
		assertEquals("50%", p50.effectiveSugarLevel());
		assertEquals("ING-CUP-XL", p50.cupCode());
		assertEquals(0, new BigDecimal("270").compareTo(p50.ingredients().get(0).adjustedQuantity()));
		assertEquals(0, new BigDecimal("540.00").compareTo(p50.ingredients().get(0).totalQuantity()));
		assertEquals(0, new BigDecimal("30").compareTo(p50.ingredients().get(1).adjustedQuantity()));
		assertEquals(0, new BigDecimal("60.00").compareTo(p50.ingredients().get(1).totalQuantity()));

		RecipePreviewResponse pZero = recipeService.preview(10L, null, "XL", "0%", 1);
		assertEquals("30%", pZero.effectiveSugarLevel());
		assertEquals(0, new BigDecimal("250").compareTo(pZero.ingredients().get(0).adjustedQuantity()));
		assertEquals(0, new BigDecimal("50").compareTo(pZero.ingredients().get(1).adjustedQuantity()));
	}

	@Test
	void syrupReductionHandlesMlLookupTableAndBumCounts() {
		DrinkRecipe latte = new DrinkRecipe();
		latte.setId(20L);
		latte.setDrinkName("Hồng Trà Latte Nhảy Te Te");
		latte.setCategoryGroup("Trà Latte Sữa Tươi");
		latte.setSize("L");
		latte.setCupVolumeMl(700);
		latte.setSugarRuleType("SYRUP_REDUCTION");
		latte.setDefaultSugarLevel("100%");
		latte.addIngredient(new DrinkRecipeIngredient(cotLai, new BigDecimal("150"), "ml", "TEA", false));
		latte.addIngredient(new DrinkRecipeIngredient(sugarBum, new BigDecimal("5"), "bum", "SWEETENER", true));
		latte.addIngredient(new DrinkRecipeIngredient(sugarWater, new BigDecimal("80"), "ml", "SWEETENER", true));
		recipeStore.put(latte.getId(), latte);

		RecipePreviewResponse p50 = recipeService.preview(20L, null, "L", "50%", 1);
		assertEquals(0, new BigDecimal("3").compareTo(p50.ingredients().get(1).adjustedQuantity()));
		assertEquals(0, new BigDecimal("40.00").compareTo(p50.ingredients().get(2).adjustedQuantity()));

		RecipePreviewResponse p30 = recipeService.preview(20L, null, "L", "30%", 1);
		assertEquals(0, new BigDecimal("1").compareTo(p30.ingredients().get(1).adjustedQuantity()));
		assertEquals(0, new BigDecimal("20").compareTo(p30.ingredients().get(2).adjustedQuantity()));

		RecipePreviewResponse p0 = recipeService.preview(20L, null, "L", "0%", 1);
		assertEquals(0, BigDecimal.ZERO.compareTo(p0.ingredients().get(1).adjustedQuantity()));
		assertEquals(0, BigDecimal.ZERO.compareTo(p0.ingredients().get(2).adjustedQuantity()));
	}

	@Test
	void processOrderPlacedDeductsRecipeIngredientsAndSizeCupIdempotently() {
		DrinkRecipe recipe = new DrinkRecipe();
		recipe.setId(30L);
		recipe.setMenuItemId(99L);
		recipe.setDrinkName("Trà Sữa Lài Lục Bảo");
		recipe.setCategoryGroup("Trà sữa đậm trà");
		recipe.setSize("XL");
		recipe.setCupVolumeMl(1000);
		recipe.setSugarRuleType("TEA_TOP_UP");
		recipe.setDefaultSugarLevel("100%");
		recipe.addIngredient(new DrinkRecipeIngredient(tsLai, new BigDecimal("300"), "ml", "BASE", false));
		recipeStore.put(recipe.getId(), recipe);

		OrderPlacedEvent event = new OrderPlacedEvent(
			1L,
			"ORD-UNIT-01",
			3,
			List.of(new OrderPlacedItem(99L, "Trà Sữa Lài Lục Bảo", 2, "XL", "50%", "100%"))
		);

		ingredientService.processOrderPlaced(event);
		// Second call with identical orderCode must be ignored idempotently
		ingredientService.processOrderPlaced(event);

		assertEquals(0, new BigDecimal("4460.00").compareTo(tsLai.getCurrentStock()));
		assertEquals(0, new BigDecimal("4940.00").compareTo(cotLai.getCurrentStock()));
		assertEquals(0, new BigDecimal("98").compareTo(cupXl.getCurrentStock()));

		assertEquals(3, txStore.size());
		assertTrue(txStore.stream().allMatch(tx -> "ORD-UNIT-01".equals(tx.getReferenceCode())));
	}

	private DrinkRecipeRepository createRecipeRepoProxy() {
		return (DrinkRecipeRepository) Proxy.newProxyInstance(
			DrinkRecipeRepository.class.getClassLoader(),
			new Class<?>[]{DrinkRecipeRepository.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "findById" -> Optional.ofNullable(recipeStore.get((Long) args[0]));
				case "findFirstByMenuItemIdAndSizeIgnoreCaseAndActiveTrue" -> recipeStore.values().stream()
					.filter(r -> Boolean.TRUE.equals(r.getActive())
						&& args[0] != null && args[0].equals(r.getMenuItemId())
						&& r.getSize().equalsIgnoreCase((String) args[1]))
					.findFirst();
				case "findFirstByDrinkNameIgnoreCaseAndSizeIgnoreCaseAndActiveTrue" -> recipeStore.values().stream()
					.filter(r -> Boolean.TRUE.equals(r.getActive())
						&& r.getDrinkName().equalsIgnoreCase((String) args[0])
						&& r.getSize().equalsIgnoreCase((String) args[1]))
					.findFirst();
				case "findAllByDrinkNameIgnoreCaseAndActiveTrueOrderByIdAsc" -> recipeStore.values().stream()
					.filter(r -> Boolean.TRUE.equals(r.getActive()) && r.getDrinkName().equalsIgnoreCase((String) args[0]))
					.toList();
				case "findAll" -> new ArrayList<>(recipeStore.values());
				default -> throw new UnsupportedOperationException("Unstubbed method: " + method.getName());
			}
		);
	}

	private IngredientRepository createIngredientRepoProxy() {
		return (IngredientRepository) Proxy.newProxyInstance(
			IngredientRepository.class.getClassLoader(),
			new Class<?>[]{IngredientRepository.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "findById" -> Optional.ofNullable(ingredientStore.get((Long) args[0]));
				case "findByCode" -> ingredientStore.values().stream()
					.filter(i -> i.getCode().equals(args[0]))
					.findFirst();
				case "save" -> {
					Ingredient ing = (Ingredient) args[0];
					ingredientStore.put(ing.getId(), ing);
					yield ing;
				}
				case "findAll" -> new ArrayList<>(ingredientStore.values());
				default -> throw new UnsupportedOperationException("Unstubbed method: " + method.getName());
			}
		);
	}

	private InventoryTransactionRepository createTxRepoProxy() {
		return (InventoryTransactionRepository) Proxy.newProxyInstance(
			InventoryTransactionRepository.class.getClassLoader(),
			new Class<?>[]{InventoryTransactionRepository.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "existsByReferenceCodeAndTransactionType" -> txStore.stream()
					.anyMatch(t -> args[0].equals(t.getReferenceCode()) && args[1].equals(t.getTransactionType()));
				case "save" -> {
					InventoryTransaction tx = (InventoryTransaction) args[0];
					txStore.add(tx);
					yield tx;
				}
				default -> throw new UnsupportedOperationException("Unstubbed method: " + method.getName());
			}
		);
	}
}
