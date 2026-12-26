package com.example.product_service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.example.product_service.entity.Category;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

	private static final String CAT_MILK_TEA_BOLD = "Trà Sữa Quá Đậm Trà";
	private static final String CAT_MILK_TEA_MIX = "Trà Sữa Mix Chuẩn Đétttt";
	private static final String CAT_LATTE = "Trà Latte Sữa Tươi";
	private static final String CAT_CREAM_BERRY = "Kem Tiramisu / Sữa - Dâu Sấy";
	private static final String CAT_FRUIT_TEA = "Trà Rất Tươi Mát";
	private static final String CAT_PURE_TEA = "Thuần Trà Tu Luyện Trên Núi";
	private static final String CAT_LEMON = "Chanh Tươi Thăng Hoa";
	private static final String CAT_TARO = "Sốt Khoai Môn Nghiền";
	private static final String CAT_TOPPING = "Topping";

	private record SeedMenuItem(String name, String description, String price, String imageUrl, String categoryName) {}

	@Bean
	CommandLineRunner initDatabase(CategoryRepository categoryRepo, MenuItemRepository menuItemRepo) {
		return args -> {
			try {
				Map<String, String> seedCategories = new LinkedHashMap<>();
				seedCategories.put(CAT_MILK_TEA_BOLD, "Trà sữa đậm vị trà (Size L 700ml, XL 1000ml, 2XL 1300ml)");
				seedCategories.put(CAT_MILK_TEA_MIX, "Trà sữa Mix full topping chuẩn vị (Size L, XL)");
				seedCategories.put(CAT_LATTE, "Hồng trà, Lục trà Latte, Bí đao Latte & Sữa tươi trân châu");
				seedCategories.put(CAT_CREAM_BERRY, "Thức uống phủ Kem Tiramisu / Kem Sữa & Dâu Sấy");
				seedCategories.put(CAT_FRUIT_TEA, "Lục trà trái cây nhiệt đới tươi mát");
				seedCategories.put(CAT_PURE_TEA, "Thuần trà nguyên lá & Bí đao thanh nhiệt");
				seedCategories.put(CAT_LEMON, "Nước chanh tươi & Trà chanh giải khát");
				seedCategories.put(CAT_TARO, "Trà sữa & Sữa tươi kết hợp Sốt Khoai Môn Nghiền");
				seedCategories.put(CAT_TOPPING, "Topping chuẩn quán (đồng giá mọi size ly)");

				Map<String, Category> categoryMap = new LinkedHashMap<>();
				for (Category existing : categoryRepo.findAll()) {
					categoryMap.put(existing.getName(), existing);
				}
				for (Map.Entry<String, String> entry : seedCategories.entrySet()) {
					Category cat = categoryMap.get(entry.getKey());
					if (cat == null) {
						cat = categoryRepo.save(new Category(null, entry.getKey(), entry.getValue()));
						categoryMap.put(cat.getName(), cat);
					} else if (!entry.getValue().equals(cat.getDescription())) {
						cat.setDescription(entry.getValue());
						categoryRepo.save(cat);
					}
				}

				List<SeedMenuItem> seedItems = buildPdfSeedItems();
				Map<String, SeedMenuItem> seedByLowerName = new LinkedHashMap<>();
				for (SeedMenuItem s : seedItems) {
					seedByLowerName.put(s.name().toLowerCase(Locale.ROOT), s);
				}

				List<MenuItem> existingItems = menuItemRepo.findAll();
				Map<String, MenuItem> existingByLowerName = new LinkedHashMap<>();
				for (MenuItem item : existingItems) {
					String key = item.getName() == null ? "" : item.getName().trim().toLowerCase(Locale.ROOT);
					SeedMenuItem targetSeed = seedByLowerName.get(key);
					if (targetSeed == null) {
						// Xóa các món mẫu cũ không nằm trong bảng công thức chuẩn
						menuItemRepo.delete(item);
						continue;
					}

					boolean changed = false;
					if (item.getStockQuantity() == null) {
						item.setStockQuantity(50);
						changed = true;
					}
					if (item.getOrderCount() == null) {
						item.setOrderCount(0);
						changed = true;
					}
					Category targetCat = categoryMap.get(targetSeed.categoryName());
					if (targetCat != null && (item.getCategory() == null || !targetCat.getId().equals(item.getCategory().getId()))) {
						item.setCategory(targetCat);
						changed = true;
					}
					if (item.getImageUrl() == null || item.getImageUrl().isBlank() || item.getImageUrl().contains("example.com")) {
						item.setImageUrl(targetSeed.imageUrl());
						changed = true;
					}
					if (changed) {
						menuItemRepo.save(item);
					}
					existingByLowerName.put(key, item);
				}

				for (SeedMenuItem seed : seedItems) {
					String key = seed.name().toLowerCase(Locale.ROOT);
					if (!existingByLowerName.containsKey(key)) {
						Category cat = categoryMap.get(seed.categoryName());
						menuItemRepo.save(new MenuItem(
							null,
							seed.name(),
							seed.description(),
							new BigDecimal(seed.price()),
							true,
							seed.imageUrl(),
							cat
						));
					}
				}

				// Dọn các danh mục cũ không còn món nào và không thuộc 9 nhóm công thức
				Set<Long> usedCategoryIds = menuItemRepo.findAll().stream()
					.map(MenuItem::getCategory)
					.filter(c -> c != null)
					.map(Category::getId)
					.collect(Collectors.toSet());
				List<Category> obsoleteCategories = new ArrayList<>();
				for (Category c : categoryRepo.findAll()) {
					if (!seedCategories.containsKey(c.getName()) && !usedCategoryIds.contains(c.getId())) {
						obsoleteCategories.add(c);
					}
				}
				if (!obsoleteCategories.isEmpty()) {
					categoryRepo.deleteAll(obsoleteCategories);
				}
			} catch (Exception e) {
				System.err.println("Data initialization skipped: " + e.getMessage());
			}
		};
	}

	private List<SeedMenuItem> buildPdfSeedItems() {
		return List.of(
			// 1. TRÀ SỮA QUÁ ĐẬM TRÀ (8 món)
			new SeedMenuItem("Trà Sữa Lài Lục Bảo", "Trà sữa lài đậm vị trà (200/300/400ml)", "32000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Nguyên Vị Thăng Hoa", "Trà sữa nguyên vị thơm béo cân bằng (200/300/400ml)", "32000", "/images/menu/trasua_tranchau.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Ô Long Lục Vân", "Trà sữa Ô Long rang nhẹ hậu ngọt thanh (200/300/400ml)", "35000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Choco", "Trà sữa lài + 1 vòng socola quanh thành ly", "36000", "/images/menu/tiramisu.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Hạnh Nhân", "Trà sữa lài + syrup hạnh nhân (7/12/15ml)", "36000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Bí Đao", "Trà sữa lài + cốt bí đao (mặc định 50% đường)", "36000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Dâu Rừng", "Trà sữa lài + sốt dâu quanh thành ly (20/40/60ml)", "38000", "/images/menu/cheesecake.jpg", CAT_MILK_TEA_BOLD),
			new SeedMenuItem("Trà Sữa Xoài Lộc Phát - Phát Tài", "Trà sữa lài + sốt xoài quanh thành ly (30/50/70ml)", "38000", "/images/menu/mousse_chanhday.jpg", CAT_MILK_TEA_BOLD),

			// 2. TRÀ SỮA MIX CHUẨN ĐÉTTTT (5 món)
			new SeedMenuItem("Lài Sữa Phú Quý", "Trà sữa lài + combo 1/3 vá 4 loại topping + 1 PM mặn (L/XL)", "45000", "/images/menu/trasua_tranchau.jpg", CAT_MILK_TEA_MIX),
			new SeedMenuItem("Nguyên Vị Phú Quý", "Trà sữa nguyên vị + combo 1/3 vá 4 loại topping + 1 PM mặn (L/XL)", "45000", "/images/menu/trasua_tranchau.jpg", CAT_MILK_TEA_MIX),
			new SeedMenuItem("Lục Trà Sữa X2 Phô Mai", "Trà sữa lài + 1 phần PM tươi + 1 thạch siêu PM (L/XL)", "44000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_MIX),
			new SeedMenuItem("Lục Trà Sữa X3 Phô Mai", "Trà sữa lài + 1 PM tươi + 1 thạch siêu PM + 1 PM mặn (L/XL)", "48000", "/images/menu/trasua_olong.jpg", CAT_MILK_TEA_MIX),
			new SeedMenuItem("Trà Sữa Trôm Trôm", "Trà sữa nguyên vị + hạnh nhân + 2 trái chôm chôm (L/XL)", "44000", "/images/menu/tra_vai.jpg", CAT_MILK_TEA_MIX),

			// 3. TRÀ LATTE SỮA TƯƠI (6 món)
			new SeedMenuItem("Hồng Trà Latte Nhảy Te Te", "Cốt hồng trà + sữa tươi + đường (5/7/9 bum) + 1 sương sáo", "38000", "/images/menu/bac_xiu.jpg", CAT_LATTE),
			new SeedMenuItem("Lục Trà Latte Uống Cười Hehe", "Cốt trà lài + sữa tươi + đường (5/7/9 bum) + 1 sương sáo", "38000", "/images/menu/trasua_matcha.jpg", CAT_LATTE),
			new SeedMenuItem("Bí Đao Latte", "Sữa tươi + cốt bí đao + 1 sương sáo", "38000", "/images/menu/bac_xiu.jpg", CAT_LATTE),
			new SeedMenuItem("Sữa Tươi Trân Châu Đen", "Sữa tươi + nước đường đen + 1 vá trân châu đen", "38000", "/images/menu/trasua_tranchau.jpg", CAT_LATTE),
			new SeedMenuItem("Sữa Socola Trân Châu", "Sữa tươi đường đen + 1 vá TC đen + 1 vòng socola quanh ly", "40000", "/images/menu/tiramisu.jpg", CAT_LATTE),
			new SeedMenuItem("Sữa Tươi Hạnh Nhân Trân Châu", "Sữa tươi đường đen + 10ml hạnh nhân + 1 vá TC đen", "40000", "/images/menu/bac_xiu.jpg", CAT_LATTE),

			// 4. KEM TIRAMISU / SỮA - DÂU SẤY (4 món)
			new SeedMenuItem("Hồng Trà Kem Tiramisu / Kem Sữa", "150ml cốt hồng trà + 40ml đường nước + 1 vá kem (Size L)", "38000", "/images/menu/tiramisu.jpg", CAT_CREAM_BERRY),
			new SeedMenuItem("Lục Trà Kem Tiramisu / Kem Sữa", "150ml cốt trà lài + 40ml đường + 1/2 TC trắng + 1 vá kem (Size L)", "38000", "/images/menu/cappuccino.jpg", CAT_CREAM_BERRY),
			new SeedMenuItem("Trà Sữa Dâu Sấy Kem Tiramisu / Kem Sữa", "Trà sữa lài + sốt dâu quanh ly + 1 vá kem + dâu sấy", "45000", "/images/menu/cheesecake.jpg", CAT_CREAM_BERRY),
			new SeedMenuItem("Sữa Tươi Dâu Sấy Kem Tiramisu / Kem Sữa", "Sữa tươi + sốt dâu quanh ly + đường trắng + 1 vá kem + dâu sấy", "46000", "/images/menu/cheesecake.jpg", CAT_CREAM_BERRY),

			// 5. TRÀ RẤT TƯƠI MÁT (6 món)
			new SeedMenuItem("Lục Trà Chanh Dây", "Cốt trà lài + đường + mứt chanh dây + cốt chanh + TC trắng", "34000", "/images/menu/mousse_chanhday.jpg", CAT_FRUIT_TEA),
			new SeedMenuItem("Lục Trà Xoài Mãi Keo", "Cốt trà lài + đường + mứt xoài + cốt chanh + TC trắng", "35000", "/images/menu/tradao_camsa.jpg", CAT_FRUIT_TEA),
			new SeedMenuItem("Lục Trà Vải Dâu Tây", "Cốt trà lài + đường + mứt dâu + syrup vải + chanh + TC trắng", "36000", "/images/menu/tra_vai.jpg", CAT_FRUIT_TEA),
			new SeedMenuItem("Lục Trà Mãng Cầu May", "Cốt trà lài + đường + mứt mãng cầu + cốt chanh + TC trắng", "36000", "/images/menu/tra_dao.jpg", CAT_FRUIT_TEA),
			new SeedMenuItem("Lục Trà Ổi Nữ Hoàng", "Cốt trà lài + đường + mứt ổi + cốt chanh + TC trắng", "36000", "/images/menu/tra_vai.jpg", CAT_FRUIT_TEA),
			new SeedMenuItem("Trà Xanh Kiwi Vãi", "Cốt trà lài + đường + mứt kiwi + syrup vải + chanh + TC trắng", "36000", "/images/menu/matcha_daxay.jpg", CAT_FRUIT_TEA),

			// 6. THUẦN TRÀ TU LUYỆN TRÊN NÚI (5 món)
			new SeedMenuItem("Lục Trà Thăng Hoa Ngọc Trai", "Cốt trà lài + đường nước + trân châu trắng 3Q", "28000", "/images/menu/tra_dao.jpg", CAT_PURE_TEA),
			new SeedMenuItem("Hồng Trà Giải Toả Trên Núi", "Cốt hồng trà ủ đậm + đường nước", "25000", "/images/menu/tradao_camsa.jpg", CAT_PURE_TEA),
			new SeedMenuItem("Hồng Trà Bí Đao Vải", "Cốt hồng trà + cốt bí đao ngọt dịu", "29000", "/images/menu/tra_vai.jpg", CAT_PURE_TEA),
			new SeedMenuItem("Trà Đường Miền Tây", "Cốt trà lài + đường nước + 100ml nước sôi để nguội", "25000", "/images/menu/tra_dao.jpg", CAT_PURE_TEA),
			new SeedMenuItem("Trà Bí Đao Thăng Hoa", "Cốt trà lài + cốt bí đao thanh nhiệt", "29000", "/images/menu/tra_dao.jpg", CAT_PURE_TEA),

			// 7. CHANH TƯƠI THĂNG HOA (5 món)
			new SeedMenuItem("Nước Chanh Tươi Việt Nam", "Đường nước + cốt chanh tươi (20/30/40ml) + nước lọc", "25000", "/images/menu/nuoc_cam.jpg", CAT_LEMON),
			new SeedMenuItem("Hồng Trà Chanh", "Đường nước + cốt chanh tươi + cốt hồng trà (250/350/450ml)", "28000", "/images/menu/tradao_camsa.jpg", CAT_LEMON),
			new SeedMenuItem("Trà Lài Chanh", "Đường nước + cốt chanh tươi + cốt trà lài (250/350/450ml)", "28000", "/images/menu/tra_dao.jpg", CAT_LEMON),
			new SeedMenuItem("Bí Đao Chanh", "Cốt hồng trà + cốt bí đao + cốt chanh tươi", "30000", "/images/menu/nuoc_cam.jpg", CAT_LEMON),
			new SeedMenuItem("Bảo Bối Thăng Hoa", "Trà lài chanh + 1/3 vá 4 loại topping + 1 phần sương sáo (L/XL)", "42000", "/images/menu/tradao_camsa.jpg", CAT_LEMON),

			// 8. SỐT KHOAI MÔN NGHIỀN (4 món)
			new SeedMenuItem("Trà Sữa Lài Khoai Bự", "Trà sữa lài + 90g/110g/130g khoai môn nghiền", "42000", "/images/menu/trasua_olong.jpg", CAT_TARO),
			new SeedMenuItem("Trà Sữa Ô Long Khoai To", "Trà sữa Ô Long + 90g/110g/130g khoai môn nghiền", "44000", "/images/menu/trasua_olong.jpg", CAT_TARO),
			new SeedMenuItem("Trà Sữa Nguyên Vị Khoai Dài", "Trà sữa nguyên vị + 90g/110g/130g khoai môn nghiền", "42000", "/images/menu/trasua_tranchau.jpg", CAT_TARO),
			new SeedMenuItem("Sữa Tươi Khoai Môn", "Sữa tươi + khoai môn nghiền + đường trắng (XL/2XL)", "45000", "/images/menu/bac_xiu.jpg", CAT_TARO),

			// 9. TOPPING (19 loại)
			new SeedMenuItem("Khoai Môn Nghiền", "50g khoai môn nghiền (đồng giá mọi size ly)", "12000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("Trân Châu Trắng", "1 vá trân châu trắng 3Q", "8000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("Trân Châu Đen", "1 vá trân châu đen", "8000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("Trân Châu Hoàng Kim", "1 vá trân châu hoàng kim", "9000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("Trân Châu Khoai Môn", "1 vá trân châu khoai môn", "9000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("Thạch Cà Phê", "1 vá thạch cà phê", "8000", "/images/menu/caphe_denda.jpg", CAT_TOPPING),
			new SeedMenuItem("Thạch Dừa", "1 vá thạch dừa", "8000", "/images/menu/caphe_cotdua.jpg", CAT_TOPPING),
			new SeedMenuItem("Thạch Siêu Phô Mai", "1 viên thạch siêu phô mai", "10000", "/images/menu/cheesecake.jpg", CAT_TOPPING),
			new SeedMenuItem("Pudding Trứng", "3 viên pudding trứng", "10000", "/images/menu/mousse_chanhday.jpg", CAT_TOPPING),
			new SeedMenuItem("Sương Sáo", "3 viên / 1 phần sương sáo", "8000", "/images/menu/caphe_denda.jpg", CAT_TOPPING),
			new SeedMenuItem("Phô Mai Tươi", "3 viên / 1 phần phô mai tươi", "12000", "/images/menu/cheesecake.jpg", CAT_TOPPING),
			new SeedMenuItem("Phô Mai Mặn", "1 viên phô mai mặn", "10000", "/images/menu/cheesecake.jpg", CAT_TOPPING),
			new SeedMenuItem("Flan", "1 cái bánh flan", "12000", "/images/menu/tiramisu.jpg", CAT_TOPPING),
			new SeedMenuItem("Hạt Thuỷ Tinh Củ Năng", "1 vá hạt thuỷ tinh củ năng", "10000", "/images/menu/tra_vai.jpg", CAT_TOPPING),
			new SeedMenuItem("Kem Tiramisu", "1 vá kem Tiramisu", "12000", "/images/menu/tiramisu.jpg", CAT_TOPPING),
			new SeedMenuItem("Kem Sữa", "1 vá kem sữa", "12000", "/images/menu/cappuccino.jpg", CAT_TOPPING),
			new SeedMenuItem("Full Topping 5 Loại", "1 PM mặn + 1/3 vá TC đen + 1/3 TC trắng + 1/3 thạch CF + 1/3 thạch dừa", "18000", "/images/menu/trasua_tranchau.jpg", CAT_TOPPING),
			new SeedMenuItem("X2 Phô Mai", "1 phần phô mai tươi + 1 viên thạch siêu phô mai", "16000", "/images/menu/cheesecake.jpg", CAT_TOPPING),
			new SeedMenuItem("X3 Phô Mai", "1 PM tươi + 1 thạch siêu PM + 1 PM mặn", "20000", "/images/menu/cheesecake.jpg", CAT_TOPPING)
		);
	}
}
