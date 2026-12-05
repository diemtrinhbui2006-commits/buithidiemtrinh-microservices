package com.example.product_service;

import java.math.BigDecimal;
import java.util.List;

import com.example.product_service.entity.Category;
import com.example.product_service.entity.MenuItem;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initDatabase(CategoryRepository categoryRepo, MenuItemRepository menuItemRepo) {
		return args -> {
			try {
				if (categoryRepo.count() == 0) {
					// 1. Tao danh muc thuc don (5 categories)
					Category c1 = categoryRepo.save(new Category(null, "Cà phê", "Cà phê pha phin truyền thống và pha máy"));
					Category c2 = categoryRepo.save(new Category(null, "Trà sữa", "Các món trà sữa đậm vị trà kèm topping"));
					Category c3 = categoryRepo.save(new Category(null, "Trà trái cây", "Trà hoa quả nhiệt đới tươi mát giải nhiệt"));
					Category c4 = categoryRepo.save(new Category(null, "Đá xay & Matcha", "Các món đá xay và trà xanh Nhật Bản"));
					Category c5 = categoryRepo.save(new Category(null, "Topping", "Trân châu, thạch, pudding"));

					// 2. Tao mon thuc don (8 menu_items)
					menuItemRepo.save(new MenuItem(null, "Cà phê muối", "Cà phê nguyên chất kết hợp lớp kem muối béo ngậy", new BigDecimal("35000"), true, "https://example.com/cf-muoi.jpg", c1));
					menuItemRepo.save(new MenuItem(null, "Bạc xỉu đá", "Sữa tươi béo ngậy hòa quyện cùng cà phê phin", new BigDecimal("32000"), true, "https://example.com/bac-xiu.jpg", c1));
					menuItemRepo.save(new MenuItem(null, "Trà sữa Oolong nướng", "Trà sữa đậm vị thơm ngậy sốt nướng", new BigDecimal("45000"), true, "https://example.com/ts-oolong.jpg", c2));
					menuItemRepo.save(new MenuItem(null, "Hồng trà sữa trân châu", "Hồng trà thơm đậm kết hợp trân châu đường đen", new BigDecimal("42000"), true, "https://example.com/hong-tra-sua.jpg", c2));
					menuItemRepo.save(new MenuItem(null, "Trà đào cam sả", "Trà đào thanh ngọt kết hợp sả và cam vàng", new BigDecimal("40000"), true, "https://example.com/tra-dao.jpg", c3));
					menuItemRepo.save(new MenuItem(null, "Trà vải hoa hồng", "Trà ô long thanh mát kết hợp vải thiều ngọt dịu", new BigDecimal("42000"), true, "https://example.com/tra-vai.jpg", c3));
					menuItemRepo.save(new MenuItem(null, "Matcha Latte đá xay", "Bột trà xanh Uji kết hợp sữa tươi và kem cheese", new BigDecimal("48000"), true, "https://example.com/matcha-latte.jpg", c4));
					menuItemRepo.save(new MenuItem(null, "Trân châu đen đường đen", "Topping trân châu dẻo dai", new BigDecimal("10000"), true, "https://example.com/tran-chau.jpg", c5));
				} else {
					// Dam bao cac ban ghi cu co gia tri stockQuantity va orderCount hop le
					List<MenuItem> existingItems = menuItemRepo.findAll();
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
						if (changed) {
							menuItemRepo.save(item);
						}
					}
				}
			} catch (Exception e) {
				System.err.println("Data initialization skipped: " + e.getMessage());
			}
		};
	}
}
