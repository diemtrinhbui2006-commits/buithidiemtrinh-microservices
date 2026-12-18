package com.example.product_service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.product_service.entity.Category;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

	private static final Map<String, String> REAL_IMAGES_BY_NAME = Map.ofEntries(
		Map.entry("Cà phê muối", "/images/menu/caphe_muoi.jpg"),
		Map.entry("Cà phê đen đá", "/images/menu/caphe_denda.jpg"),
		Map.entry("Cà phê sữa đá", "/images/menu/caphe_suada.jpg"),
		Map.entry("Bạc xỉu đá", "/images/menu/bac_xiu.jpg"),
		Map.entry("Cà phê cốt dừa", "/images/menu/caphe_cotdua.jpg"),
		Map.entry("Cappuccino nóng", "/images/menu/cappuccino.jpg"),
		Map.entry("Trà sữa Oolong nướng", "/images/menu/trasua_olong.jpg"),
		Map.entry("Hồng trà sữa trân châu", "/images/menu/trasua_tranchau.jpg"),
		Map.entry("Trà sữa Matcha đậu đỏ", "/images/menu/trasua_matcha.jpg"),
		Map.entry("Trà đào cam sả", "/images/menu/tradao_camsa.jpg"),
		Map.entry("Trà đào thanh mát", "/images/menu/tra_dao.jpg"),
		Map.entry("Trà vải hoa hồng", "/images/menu/tra_vai.jpg"),
		Map.entry("Matcha Latte đá xay", "/images/menu/matcha_daxay.jpg"),
		Map.entry("Sinh tố bơ sáp Đắk Lắk", "/images/menu/sinhto_bo.jpg"),
		Map.entry("Nước cam ép nguyên chất", "/images/menu/nuoc_cam.jpg"),
		Map.entry("Tiramisu cacao", "/images/menu/tiramisu.jpg"),
		Map.entry("Cheesecake dâu tây", "/images/menu/cheesecake.jpg"),
		Map.entry("Bánh sừng bò Croissant bơ Pháp", "/images/menu/croissant.jpg"),
		Map.entry("Mousse chanh dây", "/images/menu/mousse_chanhday.jpg"),
		Map.entry("Trân châu đen đường đen", "/images/menu/trasua_tranchau.jpg")
	);

	private record SeedMenuItem(String name, String description, String price, String imageUrl, String categoryName) {}

	@Bean
	CommandLineRunner initDatabase(CategoryRepository categoryRepo, MenuItemRepository menuItemRepo) {
		return args -> {
			try {
				Map<String, String> seedCategories = new LinkedHashMap<>();
				seedCategories.put("Cà phê", "Cà phê pha phin truyền thống và pha máy");
				seedCategories.put("Trà sữa", "Các món trà sữa đậm vị trà kèm topping");
				seedCategories.put("Trà trái cây", "Trà hoa quả nhiệt đới tươi mát giải nhiệt");
				seedCategories.put("Topping", "Trân châu, thạch, pudding");
				seedCategories.put("Đá xay & Sinh tố", "Các món đá xay mát lạnh và sinh tố trái cây tươi");
				seedCategories.put("Nước ép tươi", "Nước ép trái cây nguyên chất giàu vitamin");
				seedCategories.put("Bánh ngọt", "Bánh ngọt thủ công ăn kèm cà phê và trà");

				Map<String, Category> categoryMap = new LinkedHashMap<>();
				for (Category existing : categoryRepo.findAll()) {
					categoryMap.put(existing.getName(), existing);
				}
				for (Map.Entry<String, String> entry : seedCategories.entrySet()) {
					if (!categoryMap.containsKey(entry.getKey())) {
						Category saved = categoryRepo.save(new Category(null, entry.getKey(), entry.getValue()));
						categoryMap.put(saved.getName(), saved);
					}
				}

				List<SeedMenuItem> seedItems = List.of(
					new SeedMenuItem("Cà phê muối", "Cà phê nguyên chất kết hợp lớp kem muối béo ngậy", "35000", "/images/menu/caphe_muoi.jpg", "Cà phê"),
					new SeedMenuItem("Cà phê đen đá", "Cà phê phin đậm đà hương vị truyền thống Việt Nam", "25000", "/images/menu/caphe_denda.jpg", "Cà phê"),
					new SeedMenuItem("Cà phê sữa đá", "Cà phê rang mộc hòa quyện sữa đặc thơm béo", "29000", "/images/menu/caphe_suada.jpg", "Cà phê"),
					new SeedMenuItem("Bạc xỉu đá", "Sữa tươi béo ngậy hòa quyện cùng cà phê phin", "32000", "/images/menu/bac_xiu.jpg", "Cà phê"),
					new SeedMenuItem("Cà phê cốt dừa", "Cà phê đậm vị xay cùng cốt dừa béo thơm mát lạnh", "39000", "/images/menu/caphe_cotdua.jpg", "Cà phê"),
					new SeedMenuItem("Cappuccino nóng", "Espresso chuẩn Ý phủ bọt sữa mịn màng nghệ thuật", "45000", "/images/menu/cappuccino.jpg", "Cà phê"),
					new SeedMenuItem("Trà sữa Oolong nướng", "Trà sữa đậm vị thơm ngậy sốt nướng", "45000", "/images/menu/trasua_olong.jpg", "Trà sữa"),
					new SeedMenuItem("Hồng trà sữa trân châu", "Hồng trà thơm đậm kết hợp trân châu đường đen", "42000", "/images/menu/trasua_tranchau.jpg", "Trà sữa"),
					new SeedMenuItem("Trà sữa Matcha đậu đỏ", "Matcha Nhật Bản hòa quyện sữa tươi và đậu đỏ bùi ngọt", "46000", "/images/menu/trasua_matcha.jpg", "Trà sữa"),
					new SeedMenuItem("Trà đào cam sả", "Trà đào thanh ngọt kết hợp sả và cam vàng", "40000", "/images/menu/tradao_camsa.jpg", "Trà trái cây"),
					new SeedMenuItem("Trà đào thanh mát", "Trà đen ủ lạnh kèm miếng đào vàng giòn ngọt", "38000", "/images/menu/tra_dao.jpg", "Trà trái cây"),
					new SeedMenuItem("Trà vải hoa hồng", "Trà ô long thanh mát kết hợp vải thiều ngọt dịu", "42000", "/images/menu/tra_vai.jpg", "Trà trái cây"),
					new SeedMenuItem("Matcha Latte đá xay", "Bột trà xanh Uji kết hợp sữa tươi và kem cheese", "48000", "/images/menu/matcha_daxay.jpg", "Đá xay & Sinh tố"),
					new SeedMenuItem("Sinh tố bơ sáp Đắk Lắk", "Bơ sáp dẻo mịn xay cùng sữa tươi thơm béo", "49000", "/images/menu/sinhto_bo.jpg", "Đá xay & Sinh tố"),
					new SeedMenuItem("Nước cam ép nguyên chất", "Cam vàng tươi vắt nguyên chất thanh mát giải nhiệt", "38000", "/images/menu/nuoc_cam.jpg", "Nước ép tươi"),
					new SeedMenuItem("Tiramisu cacao", "Bánh Tiramisu mềm mịn phủ bột cacao đậm đà", "45000", "/images/menu/tiramisu.jpg", "Bánh ngọt"),
					new SeedMenuItem("Cheesecake dâu tây", "Bánh phô mai nướng béo nhẹ dùng kèm sốt dâu tươi", "48000", "/images/menu/cheesecake.jpg", "Bánh ngọt"),
					new SeedMenuItem("Bánh sừng bò Croissant bơ Pháp", "Croissant vỏ giòn rụm nhiều lớp thơm lừng bơ lạt", "35000", "/images/menu/croissant.jpg", "Bánh ngọt"),
					new SeedMenuItem("Mousse chanh dây", "Lớp mousse chua ngọt thanh mát cân bằng vị béo", "42000", "/images/menu/mousse_chanhday.jpg", "Bánh ngọt"),
					new SeedMenuItem("Trân châu đen đường đen", "Topping trân châu dẻo dai nấu đường đen", "10000", "/images/menu/trasua_tranchau.jpg", "Topping")
				);

				List<MenuItem> existingItems = menuItemRepo.findAll();
				Map<String, MenuItem> existingByName = new LinkedHashMap<>();
				for (MenuItem item : existingItems) {
					boolean changed = false;
					if (item.getStockQuantity() == null) {
						item.setStockQuantity(50);
						changed = true;
					}
					if (item.getOrderCount() == null) {
						item.setOrderCount(0);
						changed = true;
					}
					String img = item.getImageUrl();
					if (img == null || img.isBlank() || img.contains("example.com")) {
						String realImg = REAL_IMAGES_BY_NAME.getOrDefault(item.getName(), "/images/menu/caphe_suada.jpg");
						item.setImageUrl(realImg);
						changed = true;
					}
					if (changed) {
						menuItemRepo.save(item);
					}
					existingByName.put(item.getName(), item);
				}

				for (SeedMenuItem seed : seedItems) {
					if (!existingByName.containsKey(seed.name())) {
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
			} catch (Exception e) {
				System.err.println("Data initialization skipped: " + e.getMessage());
			}
		};
	}
}
