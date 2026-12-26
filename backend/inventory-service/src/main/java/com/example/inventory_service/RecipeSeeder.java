package com.example.inventory_service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.inventory_service.client.MenuClient;
import com.example.inventory_service.dto.MenuItemSummaryResponse;
import com.example.inventory_service.entity.DrinkRecipe;
import com.example.inventory_service.entity.DrinkRecipeIngredient;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.repository.DrinkRecipeRepository;
import com.example.inventory_service.repository.IngredientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotently seeds drink and topping recipes by size (L 700ml, XL 1000ml, 2XL 1300ml, ALL)
 * matching the standardized shop formula manual and synchronizes category groups & menuItemIds.
 */
@Component
public class RecipeSeeder {

	private static final String GRP_MILK_TEA = "Trà Sữa Quá Đậm Trà";
	private static final String GRP_MIX_TEA = "Trà Sữa Mix Chuẩn Đétttt";
	private static final String GRP_LATTE = "Trà Latte Sữa Tươi";
	private static final String GRP_KEM_DAU = "Kem Tiramisu / Sữa - Dâu Sấy";
	private static final String GRP_FRUIT_TEA = "Trà Rất Tươi Mát";
	private static final String GRP_PURE_TEA = "Thuần Trà Tu Luyện Trên Núi";
	private static final String GRP_LEMON = "Chanh Tươi Thăng Hoa";
	private static final String GRP_TARO = "Sốt Khoai Môn Nghiền";
	private static final String GRP_TOPPING = "Topping";
	private static final String LEGACY_COFFEE_GROUP = "Cà phê & Đặc sản quán";

	private static final Map<String, String> LEGACY_GROUP_RENAMES = Map.of(
		"Trà sữa đậm trà", GRP_MILK_TEA,
		"Trà sữa Mix chuẩn vị", GRP_MIX_TEA,
		"Kem Tiramisu & Dâu Sấy", GRP_KEM_DAU,
		"Trà trái cây tươi mát", GRP_FRUIT_TEA,
		"Thuần trà", GRP_PURE_TEA,
		"Chanh tươi thăng hoa", GRP_LEMON
	);

	private final DrinkRecipeRepository recipeRepository;
	private final IngredientRepository ingredientRepository;
	private final MenuClient menuClient;

	public RecipeSeeder(
		DrinkRecipeRepository recipeRepository,
		IngredientRepository ingredientRepository,
		MenuClient menuClient
	) {
		this.recipeRepository = recipeRepository;
		this.ingredientRepository = ingredientRepository;
		this.menuClient = menuClient;
	}

	@Transactional
	public void seedAll() {
		cleanupAndNormalizeExistingRecipes();

		Map<String, Ingredient> byCode = ingredientRepository.findAll().stream()
			.collect(Collectors.toMap(Ingredient::getCode, ing -> ing, (a, b) -> a));

		seedMilkTeaBoldGroup(byCode);
		seedMilkTeaMixGroup(byCode);
		seedLatteAndFreshMilkGroup(byCode);
		seedCreamAndDriedStrawberryGroup(byCode);
		seedFruitTeaGroup(byCode);
		seedPureTeaGroup(byCode);
		seedLemonGroup(byCode);
		seedTaroGroup(byCode);
		seedToppingGroup(byCode);

		syncMenuItemIds();
	}

	private void cleanupAndNormalizeExistingRecipes() {
		List<DrinkRecipe> existing = recipeRepository.findAll();
		List<DrinkRecipe> toDelete = new ArrayList<>();
		List<DrinkRecipe> toUpdate = new ArrayList<>();
		for (DrinkRecipe r : existing) {
			if (LEGACY_COFFEE_GROUP.equalsIgnoreCase(r.getCategoryGroup())) {
				toDelete.add(r);
				continue;
			}
			String renamed = LEGACY_GROUP_RENAMES.get(r.getCategoryGroup());
			if (renamed != null && !renamed.equals(r.getCategoryGroup())) {
				r.setCategoryGroup(renamed);
				r.setUpdatedAt(LocalDateTime.now());
				toUpdate.add(r);
			}
		}
		if (!toDelete.isEmpty()) {
			recipeRepository.deleteAll(toDelete);
		}
		if (!toUpdate.isEmpty()) {
			recipeRepository.saveAll(toUpdate);
		}
	}

	@Transactional
	public int syncMenuItemIds() {
		List<MenuItemSummaryResponse> menuItems = menuClient.getAllMenuItemsSafe();
		if (menuItems.isEmpty()) {
			return 0;
		}
		Map<String, Long> menuIdByLowerName = new LinkedHashMap<>();
		for (MenuItemSummaryResponse item : menuItems) {
			if (item != null && item.id() != null && item.name() != null) {
				menuIdByLowerName.put(item.name().trim().toLowerCase(Locale.ROOT), item.id());
			}
		}
		int updated = 0;
		for (DrinkRecipe r : recipeRepository.findAll()) {
			Long matchedId = menuIdByLowerName.get(r.getDrinkName().trim().toLowerCase(Locale.ROOT));
			if (matchedId != null && !matchedId.equals(r.getMenuItemId())) {
				r.setMenuItemId(matchedId);
				recipeRepository.save(r);
				updated++;
			}
		}
		return updated;
	}

	private void seedMilkTeaBoldGroup(Map<String, Ingredient> m) {
		seedTeaTopUpTriple(m, "Trà Sữa Lài Lục Bảo", GRP_MILK_TEA, "ING-TS-LAI", "100%",
			"50% đường: giảm 30ml trà sữa + thêm 30ml cốt trà; 30% (tối thiểu): giảm 50ml + thêm 50ml cốt trà",
			List.of(), List.of(), List.of());

		seedTeaTopUpTriple(m, "Trà Sữa Nguyên Vị Thăng Hoa", GRP_MILK_TEA, "ING-TS-NV", "100%",
			"Trà sữa nguyên vị đậm trà; giảm đường bù cốt trà tương ứng",
			List.of(), List.of(), List.of());

		seedTeaTopUpTriple(m, "Trà Sữa Ô Long Lục Vân", GRP_MILK_TEA, "ING-TS-OLONG", "100%",
			"Trà sữa Ô Long; giảm đường bù cốt trà tương ứng",
			List.of(), List.of(), List.of());

		seedTeaTopUpTriple(m, "Trà Sữa Choco", GRP_MILK_TEA, "ING-TS-LAI", "100%",
			"Quét sốt socola quanh thành ly",
			List.of(line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)),
			List.of(line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)),
			List.of(line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Hạnh Nhân", GRP_MILK_TEA, "ING-TS-LAI", "100%",
			"Syrup hạnh nhân theo size: 7ml / 12ml / 15ml",
			List.of(line(m, "ING-ALMOND", 7, "FLAVOR", false)),
			List.of(line(m, "ING-ALMOND", 12, "FLAVOR", false)),
			List.of(line(m, "ING-ALMOND", 15, "FLAVOR", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Bí Đao", GRP_MILK_TEA, "ING-TS-LAI", "50%",
			"Mặc định 50% đường: cốt bí đao tạo ngọt dịu",
			List.of(line(m, "ING-COT-BIDAO", 30, "FLAVOR", false)),
			List.of(line(m, "ING-COT-BIDAO", 50, "FLAVOR", false)),
			List.of(line(m, "ING-COT-BIDAO", 70, "FLAVOR", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Dâu Rừng", GRP_MILK_TEA, "ING-TS-LAI", "100%",
			"Quét sốt dâu quanh thành ly: 20ml / 40ml / 60ml",
			List.of(line(m, "ING-SAUCE-DAU", 20, "FLAVOR", false)),
			List.of(line(m, "ING-SAUCE-DAU", 40, "FLAVOR", false)),
			List.of(line(m, "ING-SAUCE-DAU", 60, "FLAVOR", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Xoài Lộc Phát - Phát Tài", GRP_MILK_TEA, "ING-TS-LAI", "100%",
			"Quét sốt xoài quanh thành ly: 30ml / 50ml / 70ml",
			List.of(line(m, "ING-SAUCE-XOAI", 30, "FLAVOR", false)),
			List.of(line(m, "ING-SAUCE-XOAI", 50, "FLAVOR", false)),
			List.of(line(m, "ING-SAUCE-XOAI", 70, "FLAVOR", false)));
	}

	private void seedMilkTeaMixGroup(Map<String, Ingredient> m) {
		List<SeedLine> full5Toppings = List.of(
			line(m, "ING-TC-DEN", 0.33, "TOPPING", false),
			line(m, "ING-TC-TRANG", 0.33, "TOPPING", false),
			line(m, "ING-THACH-CF", 0.33, "TOPPING", false),
			line(m, "ING-THACH-DUA", 0.33, "TOPPING", false),
			line(m, "ING-PM-MAN", 1, "TOPPING", false)
		);

		seedMixDrinkLAndXL(m, "Lài Sữa Phú Quý", "ING-TS-LAI", full5Toppings,
			"Combo 5 topping định lượng chuẩn cho cả ly L và XL");
		seedMixDrinkLAndXL(m, "Nguyên Vị Phú Quý", "ING-TS-NV", full5Toppings,
			"Combo 5 topping định lượng chuẩn cho cả ly L và XL");

		List<SeedLine> x2Cheese = List.of(
			line(m, "ING-PM-TUOI", 1, "TOPPING", false),
			line(m, "ING-THACH-PM", 1, "TOPPING", false)
		);
		seedMixDrinkLAndXL(m, "Lục Trà Sữa X2 Phô Mai", "ING-TS-LAI", x2Cheese,
			"1 phần phô mai tươi (3 viên) + 1 viên thạch siêu phô mai");

		List<SeedLine> x3Cheese = List.of(
			line(m, "ING-PM-TUOI", 1, "TOPPING", false),
			line(m, "ING-THACH-PM", 1, "TOPPING", false),
			line(m, "ING-PM-MAN", 1, "TOPPING", false)
		);
		seedMixDrinkLAndXL(m, "Lục Trà Sữa X3 Phô Mai", "ING-TS-LAI", x3Cheese,
			"1 phần phô mai tươi + 1 thạch siêu phô mai + 1 phô mai mặn");

		saveRecipeIfAbsent("Trà Sữa Trôm Trôm", GRP_MIX_TEA, "L", 700, "TEA_TOP_UP", "100%",
			"7ml syrup hạnh nhân + 2 trái chôm chôm",
			List.of(
				line(m, "ING-TS-NV", 200, "BASE", false),
				line(m, "ING-ALMOND", 7, "FLAVOR", false),
				line(m, "ING-RAMBUTAN", 2, "TOPPING", false)
			));
		saveRecipeIfAbsent("Trà Sữa Trôm Trôm", GRP_MIX_TEA, "XL", 1000, "TEA_TOP_UP", "100%",
			"12ml syrup hạnh nhân + 2 trái chôm chôm",
			List.of(
				line(m, "ING-TS-NV", 300, "BASE", false),
				line(m, "ING-ALMOND", 12, "FLAVOR", false),
				line(m, "ING-RAMBUTAN", 2, "TOPPING", false)
			));
	}

	private void seedLatteAndFreshMilkGroup(Map<String, Ingredient> m) {
		seedSyrupTriple(m, "Hồng Trà Latte Nhảy Te Te", GRP_LATTE, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-COT-HONG", 150, "TEA", false),
				line(m, "ING-MILK", 120, "BASE", false),
				line(m, "ING-SUGAR-BUM", 5, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-HONG", 230, "TEA", false),
				line(m, "ING-MILK", 140, "BASE", false),
				line(m, "ING-SUGAR-BUM", 7, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-HONG", 330, "TEA", false),
				line(m, "ING-MILK", 170, "BASE", false),
				line(m, "ING-SUGAR-BUM", 9, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			"Sương sáo mặc định 1 phần (3 viên); 50% giảm 2 bum, 30% giảm 4 bum");

		seedSyrupTriple(m, "Lục Trà Latte Uống Cười Hehe", GRP_LATTE, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-COT-LAI", 150, "TEA", false),
				line(m, "ING-MILK", 120, "BASE", false),
				line(m, "ING-SUGAR-BUM", 5, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 230, "TEA", false),
				line(m, "ING-MILK", 140, "BASE", false),
				line(m, "ING-SUGAR-BUM", 7, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 330, "TEA", false),
				line(m, "ING-MILK", 170, "BASE", false),
				line(m, "ING-SUGAR-BUM", 9, "SWEETENER", true),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			"Sương sáo mặc định 1 phần (3 viên); đường pha theo bum");

		seedSyrupTriple(m, "Bí Đao Latte", GRP_LATTE, "NONE",
			List.of(
				line(m, "ING-MILK", 150, "BASE", false),
				line(m, "ING-COT-BIDAO", 100, "FLAVOR", false),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 230, "BASE", false),
				line(m, "ING-COT-BIDAO", 120, "FLAVOR", false),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 330, "BASE", false),
				line(m, "ING-COT-BIDAO", 150, "FLAVOR", false),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			),
			"Ngọt tự nhiên từ cốt bí đao, không gia giảm thêm đường");

		seedSyrupTriple(m, "Sữa Tươi Trân Châu Đen", GRP_LATTE, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-MILK", 200, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 30, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 300, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 40, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 400, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 50, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			"Sữa tươi 200/300/400ml + đường đen giảm theo mức đường + 1 vá TC đen");

		seedSyrupTriple(m, "Sữa Socola Trân Châu", GRP_LATTE, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-MILK", 200, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 30, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false),
				line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)
			),
			List.of(
				line(m, "ING-MILK", 300, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 40, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false),
				line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)
			),
			List.of(
				line(m, "ING-MILK", 400, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 50, "SWEETENER", true),
				line(m, "ING-TC-DEN", 1, "TOPPING", false),
				line(m, "ING-CHOCO-RING", 1, "FLAVOR", false)
			),
			"Quét sốt socola quanh thành ly");

		seedSyrupTriple(m, "Sữa Tươi Hạnh Nhân Trân Châu", GRP_LATTE, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-MILK", 200, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 30, "SWEETENER", true),
				line(m, "ING-ALMOND", 10, "FLAVOR", false),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 300, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 40, "SWEETENER", true),
				line(m, "ING-ALMOND", 10, "FLAVOR", false),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 400, "BASE", false),
				line(m, "ING-BROWN-SUGAR", 50, "SWEETENER", true),
				line(m, "ING-ALMOND", 10, "FLAVOR", false),
				line(m, "ING-TC-DEN", 1, "TOPPING", false)
			),
			"10ml syrup hạnh nhân cố định mọi size");
	}

	private void seedCreamAndDriedStrawberryGroup(Map<String, Ingredient> m) {
		saveRecipeIfAbsent("Hồng Trà Kem Tiramisu / Kem Sữa", GRP_KEM_DAU, "L", 700, "SYRUP_REDUCTION", "100%",
			"Cốt hồng trà 150ml + 40ml đường + 1 vá kem Tiramisu/Kem sữa",
			List.of(
				line(m, "ING-COT-HONG", 150, "TEA", false),
				line(m, "ING-SUGAR-WATER", 40, "SWEETENER", true),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false)
			));

		saveRecipeIfAbsent("Lục Trà Kem Tiramisu / Kem Sữa", GRP_KEM_DAU, "L", 700, "SYRUP_REDUCTION", "100%",
			"Cốt trà lài 150ml + 40ml đường + 0.5 vá TC trắng + 1 vá kem",
			List.of(
				line(m, "ING-COT-LAI", 150, "TEA", false),
				line(m, "ING-SUGAR-WATER", 40, "SWEETENER", true),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false)
			));

		seedTeaTopUpTriple(m, "Trà Sữa Dâu Sấy Kem Tiramisu / Kem Sữa", GRP_KEM_DAU, "ING-TS-LAI", "100%",
			"Sốt dâu 20/40/60ml + 1 vá kem + dâu sấy 3/4/4 trái",
			List.of(
				line(m, "ING-SAUCE-DAU", 20, "FLAVOR", false),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 3, "TOPPING", false)
			),
			List.of(
				line(m, "ING-SAUCE-DAU", 40, "FLAVOR", false),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 4, "TOPPING", false)
			),
			List.of(
				line(m, "ING-SAUCE-DAU", 60, "FLAVOR", false),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 4, "TOPPING", false)
			));

		seedSyrupTriple(m, "Sữa Tươi Dâu Sấy Kem Tiramisu / Kem Sữa", GRP_KEM_DAU, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-MILK", 150, "BASE", false),
				line(m, "ING-SAUCE-DAU", 20, "FLAVOR", false),
				line(m, "ING-SUGAR-WATER", 20, "SWEETENER", true),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 3, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 250, "BASE", false),
				line(m, "ING-SAUCE-DAU", 40, "FLAVOR", false),
				line(m, "ING-SUGAR-WATER", 30, "SWEETENER", true),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 4, "TOPPING", false)
			),
			List.of(
				line(m, "ING-MILK", 350, "BASE", false),
				line(m, "ING-SAUCE-DAU", 60, "FLAVOR", false),
				line(m, "ING-SUGAR-WATER", 40, "SWEETENER", true),
				line(m, "ING-KEM-TIRA", 1, "TOPPING", false),
				line(m, "ING-STRAWBERRY", 4, "TOPPING", false)
			),
			"Sữa tươi + sốt dâu + đường nước giảm theo mức + 1 vá kem + dâu sấy");
	}

	private void seedFruitTeaGroup(Map<String, Ingredient> m) {
		seedSimpleFruitTea(m, "Lục Trà Chanh Dây", "ING-JAM-CHANHDAY", 30, 50, 70);
		seedSimpleFruitTea(m, "Lục Trà Xoài Mãi Keo", "ING-JAM-XOAI", 30, 50, 70);
		seedSimpleFruitTea(m, "Lục Trà Mãng Cầu May", "ING-JAM-MANGCAU", 30, 50, 70);
		seedSimpleFruitTea(m, "Lục Trà Ổi Nữ Hoàng", "ING-JAM-OI", 50, 60, 70);

		seedSyrupTriple(m, "Lục Trà Vải Dâu Tây", GRP_FRUIT_TEA, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-COT-LAI", 150, "TEA", false),
				line(m, "ING-SUGAR-WATER", 30, "SWEETENER", true),
				line(m, "ING-JAM-DAU", 20, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 10, "FLAVOR", false),
				line(m, "ING-LEMON", 5, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 250, "TEA", false),
				line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true),
				line(m, "ING-JAM-DAU", 40, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 20, "FLAVOR", false),
				line(m, "ING-LEMON", 10, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 350, "TEA", false),
				line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true),
				line(m, "ING-JAM-DAU", 50, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 30, "FLAVOR", false),
				line(m, "ING-LEMON", 15, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 1, "TOPPING", false)
			),
			"Mix mứt dâu + syrup vải + chanh tươi + TC trắng");

		seedSyrupTriple(m, "Trà Xanh Kiwi Vãi", GRP_FRUIT_TEA, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-COT-LAI", 150, "TEA", false),
				line(m, "ING-SUGAR-WATER", 30, "SWEETENER", true),
				line(m, "ING-JAM-KIWI", 20, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 10, "FLAVOR", false),
				line(m, "ING-LEMON", 5, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 250, "TEA", false),
				line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true),
				line(m, "ING-JAM-KIWI", 40, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 20, "FLAVOR", false),
				line(m, "ING-LEMON", 10, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 350, "TEA", false),
				line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true),
				line(m, "ING-JAM-KIWI", 50, "FLAVOR", false),
				line(m, "ING-SYRUP-VAI", 30, "FLAVOR", false),
				line(m, "ING-LEMON", 15, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 1, "TOPPING", false)
			),
			"Mix mứt kiwi + syrup vải + chanh tươi + TC trắng");
	}

	private void seedPureTeaGroup(Map<String, Ingredient> m) {
		seedSyrupTriple(m, "Lục Trà Thăng Hoa Ngọc Trai", GRP_PURE_TEA, "SYRUP_REDUCTION",
			List.of(line(m, "ING-COT-LAI", 150, "TEA", false), line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true), line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)),
			List.of(line(m, "ING-COT-LAI", 250, "TEA", false), line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true), line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)),
			List.of(line(m, "ING-COT-LAI", 350, "TEA", false), line(m, "ING-SUGAR-WATER", 80, "SWEETENER", true), line(m, "ING-TC-TRANG", 1, "TOPPING", false)),
			"Thuần lục trà + TC trắng 0.5 / 0.5 / 1 vá");

		seedSyrupTriple(m, "Hồng Trà Giải Toả Trên Núi", GRP_PURE_TEA, "SYRUP_REDUCTION",
			List.of(line(m, "ING-COT-HONG", 150, "TEA", false), line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true)),
			List.of(line(m, "ING-COT-HONG", 250, "TEA", false), line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true)),
			List.of(line(m, "ING-COT-HONG", 350, "TEA", false), line(m, "ING-SUGAR-WATER", 90, "SWEETENER", true)),
			"Hồng trà nguyên bản thanh mát");

		seedSyrupTriple(m, "Hồng Trà Bí Đao Vải", GRP_PURE_TEA, "NONE",
			List.of(line(m, "ING-COT-HONG", 150, "TEA", false), line(m, "ING-COT-BIDAO", 120, "FLAVOR", false)),
			List.of(line(m, "ING-COT-HONG", 210, "TEA", false), line(m, "ING-COT-BIDAO", 150, "FLAVOR", false)),
			List.of(line(m, "ING-COT-HONG", 270, "TEA", false), line(m, "ING-COT-BIDAO", 200, "FLAVOR", false)),
			"Hồng trà kết hợp cốt bí đao, không đường nước thêm");

		seedSyrupTriple(m, "Trà Đường Miền Tây", GRP_PURE_TEA, "SYRUP_REDUCTION",
			List.of(line(m, "ING-COT-LAI", 150, "TEA", false), line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true), line(m, "ING-WATER", 100, "BASE", false)),
			List.of(line(m, "ING-COT-LAI", 250, "TEA", false), line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true), line(m, "ING-WATER", 100, "BASE", false)),
			List.of(line(m, "ING-COT-LAI", 350, "TEA", false), line(m, "ING-SUGAR-WATER", 90, "SWEETENER", true), line(m, "ING-WATER", 100, "BASE", false)),
			"Thêm 100ml nước lọc cân vị trà đường truyền thống");

		seedSyrupTriple(m, "Trà Bí Đao Thăng Hoa", GRP_PURE_TEA, "NONE",
			List.of(line(m, "ING-COT-LAI", 150, "TEA", false), line(m, "ING-COT-BIDAO", 120, "FLAVOR", false)),
			List.of(line(m, "ING-COT-LAI", 210, "TEA", false), line(m, "ING-COT-BIDAO", 150, "FLAVOR", false)),
			List.of(line(m, "ING-COT-LAI", 270, "TEA", false), line(m, "ING-COT-BIDAO", 200, "FLAVOR", false)),
			"Trà lài + cốt bí đao");
	}

	private void seedLemonGroup(Map<String, Ingredient> m) {
		seedSyrupTriple(m, "Nước Chanh Tươi Việt Nam", GRP_LEMON, "SYRUP_REDUCTION",
			List.of(line(m, "ING-SUGAR-WATER", 60, "SWEETENER", true), line(m, "ING-LEMON", 20, "FLAVOR", false), line(m, "ING-WATER", 250, "BASE", false)),
			List.of(line(m, "ING-SUGAR-WATER", 80, "SWEETENER", true), line(m, "ING-LEMON", 30, "FLAVOR", false), line(m, "ING-WATER", 350, "BASE", false)),
			List.of(line(m, "ING-SUGAR-WATER", 100, "SWEETENER", true), line(m, "ING-LEMON", 40, "FLAVOR", false), line(m, "ING-WATER", 450, "BASE", false)),
			"Nước chanh tươi chuẩn vị: 20/30/40ml cốt chanh");

		seedSyrupTriple(m, "Hồng Trà Chanh", GRP_LEMON, "SYRUP_REDUCTION",
			List.of(line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true), line(m, "ING-LEMON", 20, "FLAVOR", false), line(m, "ING-COT-HONG", 250, "TEA", false)),
			List.of(line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true), line(m, "ING-LEMON", 30, "FLAVOR", false), line(m, "ING-COT-HONG", 350, "TEA", false)),
			List.of(line(m, "ING-SUGAR-WATER", 90, "SWEETENER", true), line(m, "ING-LEMON", 40, "FLAVOR", false), line(m, "ING-COT-HONG", 450, "TEA", false)),
			"Cốt hồng trà 250/350/450ml + chanh tươi");

		seedSyrupTriple(m, "Trà Lài Chanh", GRP_LEMON, "SYRUP_REDUCTION",
			List.of(line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true), line(m, "ING-LEMON", 20, "FLAVOR", false), line(m, "ING-COT-LAI", 250, "TEA", false)),
			List.of(line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true), line(m, "ING-LEMON", 30, "FLAVOR", false), line(m, "ING-COT-LAI", 350, "TEA", false)),
			List.of(line(m, "ING-SUGAR-WATER", 90, "SWEETENER", true), line(m, "ING-LEMON", 40, "FLAVOR", false), line(m, "ING-COT-LAI", 450, "TEA", false)),
			"Cốt trà lài 250/350/450ml + chanh tươi");

		seedSyrupTriple(m, "Bí Đao Chanh", GRP_LEMON, "NONE",
			List.of(line(m, "ING-COT-HONG", 150, "TEA", false), line(m, "ING-COT-BIDAO", 150, "FLAVOR", false), line(m, "ING-LEMON", 10, "FLAVOR", false)),
			List.of(line(m, "ING-COT-HONG", 210, "TEA", false), line(m, "ING-COT-BIDAO", 180, "FLAVOR", false), line(m, "ING-LEMON", 20, "FLAVOR", false)),
			List.of(line(m, "ING-COT-HONG", 270, "TEA", false), line(m, "ING-COT-BIDAO", 230, "FLAVOR", false), line(m, "ING-LEMON", 30, "FLAVOR", false)),
			"Bí đao giải nhiệt kết hợp cốt chanh");

		saveRecipeIfAbsent("Bảo Bối Thăng Hoa", GRP_LEMON, "L", 700, "SYRUP_REDUCTION", "100%",
			"Trà lài chanh full 5 topping (TC đen/trắng, thạch CF/dừa, sương sáo)",
			List.of(
				line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true),
				line(m, "ING-LEMON", 20, "FLAVOR", false),
				line(m, "ING-COT-LAI", 250, "TEA", false),
				line(m, "ING-TC-DEN", 0.33, "TOPPING", false),
				line(m, "ING-TC-TRANG", 0.33, "TOPPING", false),
				line(m, "ING-THACH-CF", 0.33, "TOPPING", false),
				line(m, "ING-THACH-DUA", 0.33, "TOPPING", false),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			));
		saveRecipeIfAbsent("Bảo Bối Thăng Hoa", GRP_LEMON, "XL", 1000, "SYRUP_REDUCTION", "100%",
			"Trà lài chanh size XL full 5 topping",
			List.of(
				line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true),
				line(m, "ING-LEMON", 30, "FLAVOR", false),
				line(m, "ING-COT-LAI", 350, "TEA", false),
				line(m, "ING-TC-DEN", 0.33, "TOPPING", false),
				line(m, "ING-TC-TRANG", 0.33, "TOPPING", false),
				line(m, "ING-THACH-CF", 0.33, "TOPPING", false),
				line(m, "ING-THACH-DUA", 0.33, "TOPPING", false),
				line(m, "ING-SUONG-SAO", 1, "TOPPING", false)
			));
	}

	private void seedTaroGroup(Map<String, Ingredient> m) {
		seedTeaTopUpTriple(m, "Trà Sữa Lài Khoai Bự", GRP_TARO, "ING-TS-LAI", "100%",
			"Khoai môn nghiền 90g / 110g / 130g",
			List.of(line(m, "ING-TARO", 90, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 110, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 130, "TOPPING", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Ô Long Khoai To", GRP_TARO, "ING-TS-OLONG", "100%",
			"Khoai môn nghiền 90g / 110g / 130g",
			List.of(line(m, "ING-TARO", 90, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 110, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 130, "TOPPING", false)));

		seedTeaTopUpTriple(m, "Trà Sữa Nguyên Vị Khoai Dài", GRP_TARO, "ING-TS-NV", "100%",
			"Khoai môn nghiền 90g / 110g / 130g",
			List.of(line(m, "ING-TARO", 90, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 110, "TOPPING", false)),
			List.of(line(m, "ING-TARO", 130, "TOPPING", false)));

		saveRecipeIfAbsent("Sữa Tươi Khoai Môn", GRP_TARO, "XL", 1000, "TARO_MILK", "100%",
			"50% và 30% đường đều giảm một nửa lượng đường còn 20ml",
			List.of(
				line(m, "ING-MILK", 250, "BASE", false),
				line(m, "ING-TARO", 110, "TOPPING", false),
				line(m, "ING-SUGAR-WATER", 40, "SWEETENER", true)
			));
		saveRecipeIfAbsent("Sữa Tươi Khoai Môn", GRP_TARO, "2XL", 1300, "TARO_MILK", "100%",
			"50% và 30% đường đều giảm một nửa lượng đường còn 30ml",
			List.of(
				line(m, "ING-MILK", 350, "BASE", false),
				line(m, "ING-TARO", 130, "TOPPING", false),
				line(m, "ING-SUGAR-WATER", 60, "SWEETENER", true)
			));
	}

	private void seedToppingGroup(Map<String, Ingredient> m) {
		seedSingleTopping(m, "Khoai Môn Nghiền", "ING-TARO", 50, "50g cho mọi size ly (giá đồng nhất)");
		seedSingleTopping(m, "Trân Châu Trắng", "ING-TC-TRANG", 1, "1 vá chuẩn (gạt ngang vá)");
		seedSingleTopping(m, "Trân Châu Đen", "ING-TC-DEN", 1, "1 vá chuẩn (gạt ngang vá)");
		seedSingleTopping(m, "Trân Châu Hoàng Kim", "ING-TC-HK", 1, "1 vá chuẩn (gạt ngang vá)");
		seedSingleTopping(m, "Trân Châu Khoai Môn", "ING-TC-KM", 1, "1 vá chuẩn (gạt ngang vá)");
		seedSingleTopping(m, "Thạch Cà Phê", "ING-THACH-CF", 1, "1 vá chuẩn");
		seedSingleTopping(m, "Thạch Dừa", "ING-THACH-DUA", 1, "1 vá chuẩn");
		seedSingleTopping(m, "Thạch Siêu Phô Mai", "ING-THACH-PM", 1, "1 viên lớn");
		seedSingleTopping(m, "Pudding Trứng", "ING-PUDDING", 3, "3 viên / phần");
		seedSingleTopping(m, "Sương Sáo", "ING-SUONG-SAO", 1, "1 phần gồm 3 viên cắt vừa");
		seedSingleTopping(m, "Phô Mai Tươi", "ING-PM-TUOI", 1, "1 phần gồm 3 viên");
		seedSingleTopping(m, "Phô Mai Mặn", "ING-PM-MAN", 1, "1 viên vuông vừa");
		seedSingleTopping(m, "Flan", "ING-FLAN", 1, "1 cái bánh flan");
		seedSingleTopping(m, "Hạt Thuỷ Tinh Củ Năng", "ING-CU-NANG", 1, "1 vá chuẩn");
		seedSingleTopping(m, "Kem Tiramisu", "ING-KEM-TIRA", 1, "1 vá phủ mặt");
		seedSingleTopping(m, "Kem Sữa", "ING-KEM-TIRA", 1, "1 vá phủ mặt");

		saveRecipeIfAbsent("Full Topping 5 Loại", GRP_TOPPING, "ALL", 0, "NONE", "100%",
			"1 viên PM mặn + 1/3 vá TC đen + 1/3 vá TC trắng + 1/3 vá thạch CF + 1/3 vá thạch dừa",
			List.of(
				line(m, "ING-PM-MAN", 1, "TOPPING", false),
				line(m, "ING-TC-DEN", 0.33, "TOPPING", false),
				line(m, "ING-TC-TRANG", 0.33, "TOPPING", false),
				line(m, "ING-THACH-CF", 0.33, "TOPPING", false),
				line(m, "ING-THACH-DUA", 0.33, "TOPPING", false)
			));

		saveRecipeIfAbsent("X2 Phô Mai", GRP_TOPPING, "ALL", 0, "NONE", "100%",
			"1 phần phô mai tươi (3 viên) + 1 viên thạch siêu phô mai",
			List.of(
				line(m, "ING-PM-TUOI", 1, "TOPPING", false),
				line(m, "ING-THACH-PM", 1, "TOPPING", false)
			));

		saveRecipeIfAbsent("X3 Phô Mai", GRP_TOPPING, "ALL", 0, "NONE", "100%",
			"1 phần phô mai tươi + 1 viên thạch siêu phô mai + 1 viên phô mai mặn",
			List.of(
				line(m, "ING-PM-TUOI", 1, "TOPPING", false),
				line(m, "ING-THACH-PM", 1, "TOPPING", false),
				line(m, "ING-PM-MAN", 1, "TOPPING", false)
			));
	}

	private void seedTeaTopUpTriple(
		Map<String, Ingredient> m,
		String drinkName,
		String group,
		String baseTeaCode,
		String defaultSugar,
		String note,
		List<SeedLine> extraL,
		List<SeedLine> extraXL,
		List<SeedLine> extra2XL
	) {
		List<SeedLine> lLines = new java.util.ArrayList<>();
		lLines.add(line(m, baseTeaCode, 200, "BASE", false));
		lLines.addAll(extraL);
		saveRecipeIfAbsent(drinkName, group, "L", 700, "TEA_TOP_UP", defaultSugar, note, lLines);

		List<SeedLine> xlLines = new java.util.ArrayList<>();
		xlLines.add(line(m, baseTeaCode, 300, "BASE", false));
		xlLines.addAll(extraXL);
		saveRecipeIfAbsent(drinkName, group, "XL", 1000, "TEA_TOP_UP", defaultSugar, note, xlLines);

		List<SeedLine> xxlLines = new java.util.ArrayList<>();
		xxlLines.add(line(m, baseTeaCode, 400, "BASE", false));
		xxlLines.addAll(extra2XL);
		saveRecipeIfAbsent(drinkName, group, "2XL", 1300, "TEA_TOP_UP", defaultSugar, note, xxlLines);
	}

	private void seedMixDrinkLAndXL(
		Map<String, Ingredient> m,
		String drinkName,
		String baseTeaCode,
		List<SeedLine> toppings,
		String note
	) {
		List<SeedLine> lLines = new java.util.ArrayList<>();
		lLines.add(line(m, baseTeaCode, 200, "BASE", false));
		lLines.addAll(toppings);
		saveRecipeIfAbsent(drinkName, GRP_MIX_TEA, "L", 700, "TEA_TOP_UP", "100%", note, lLines);

		List<SeedLine> xlLines = new java.util.ArrayList<>();
		xlLines.add(line(m, baseTeaCode, 300, "BASE", false));
		xlLines.addAll(toppings);
		saveRecipeIfAbsent(drinkName, GRP_MIX_TEA, "XL", 1000, "TEA_TOP_UP", "100%", note, xlLines);
	}

	private void seedSimpleFruitTea(
		Map<String, Ingredient> m,
		String drinkName,
		String jamCode,
		double jamL,
		double jamXL,
		double jam2XL
	) {
		seedSyrupTriple(m, drinkName, GRP_FRUIT_TEA, "SYRUP_REDUCTION",
			List.of(
				line(m, "ING-COT-LAI", 150, "TEA", false),
				line(m, "ING-SUGAR-WATER", 30, "SWEETENER", true),
				line(m, jamCode, jamL, "FLAVOR", false),
				line(m, "ING-LEMON", 5, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 250, "TEA", false),
				line(m, "ING-SUGAR-WATER", 50, "SWEETENER", true),
				line(m, jamCode, jamXL, "FLAVOR", false),
				line(m, "ING-LEMON", 10, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 0.5, "TOPPING", false)
			),
			List.of(
				line(m, "ING-COT-LAI", 350, "TEA", false),
				line(m, "ING-SUGAR-WATER", 70, "SWEETENER", true),
				line(m, jamCode, jam2XL, "FLAVOR", false),
				line(m, "ING-LEMON", 15, "FLAVOR", false),
				line(m, "ING-TC-TRANG", 1, "TOPPING", false)
			),
			"Cốt trà lài + mứt trái cây + chanh tươi + TC trắng");
	}

	private void seedSyrupTriple(
		Map<String, Ingredient> m,
		String drinkName,
		String group,
		String sugarRule,
		List<SeedLine> lLines,
		List<SeedLine> xlLines,
		List<SeedLine> xxlLines,
		String note
	) {
		saveRecipeIfAbsent(drinkName, group, "L", 700, sugarRule, "100%", note, lLines);
		saveRecipeIfAbsent(drinkName, group, "XL", 1000, sugarRule, "100%", note, xlLines);
		saveRecipeIfAbsent(drinkName, group, "2XL", 1300, sugarRule, "100%", note, xxlLines);
	}

	private void seedSingleTopping(
		Map<String, Ingredient> m,
		String name,
		String ingCode,
		double qty,
		String note
	) {
		saveRecipeIfAbsent(name, GRP_TOPPING, "ALL", 0, "NONE", "100%", note,
			List.of(line(m, ingCode, qty, "TOPPING", false)));
	}

	private void saveRecipeIfAbsent(
		String drinkName,
		String group,
		String size,
		int cupVolumeMl,
		String sugarRuleType,
		String defaultSugarLevel,
		String note,
		List<SeedLine> lines
	) {
		if (recipeRepository.existsByDrinkNameIgnoreCaseAndSizeIgnoreCase(drinkName, size)) {
			return;
		}
		DrinkRecipe recipe = new DrinkRecipe();
		recipe.setDrinkName(drinkName);
		recipe.setCategoryGroup(group);
		recipe.setSize(size);
		recipe.setCupVolumeMl(cupVolumeMl);
		recipe.setSugarRuleType(sugarRuleType);
		recipe.setDefaultSugarLevel(defaultSugarLevel);
		recipe.setNote(note);
		recipe.setActive(true);
		recipe.setUpdatedAt(LocalDateTime.now());

		for (SeedLine l : lines) {
			if (l != null && l.ingredient() != null) {
				recipe.addIngredient(new DrinkRecipeIngredient(
					l.ingredient(),
					BigDecimal.valueOf(l.qty()),
					l.ingredient().getUnit(),
					l.role(),
					l.sugarSensitive()
				));
			}
		}
		if (!recipe.getIngredients().isEmpty()) {
			recipeRepository.save(recipe);
		}
	}

	private SeedLine line(
		Map<String, Ingredient> m,
		String code,
		double qty,
		String role,
		boolean sugarSensitive
	) {
		Ingredient ing = m.get(code);
		return ing == null ? null : new SeedLine(ing, qty, role, sugarSensitive);
	}

	private record SeedLine(Ingredient ingredient, double qty, String role, boolean sugarSensitive) {}
}
