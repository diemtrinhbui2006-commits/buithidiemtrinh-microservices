package com.example.inventory_service;

import java.math.BigDecimal;
import java.util.List;

import com.example.inventory_service.entity.Expense;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.Supplier;
import com.example.inventory_service.repository.ExpenseRepository;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.SupplierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initInventoryDatabase(
		IngredientRepository repository,
		SupplierRepository supplierRepository,
		ExpenseRepository expenseRepository,
		RecipeSeeder recipeSeeder
	) {
		return args -> {
			try {
				seedIngredientsIdempotently(repository);
				seedSuppliersAndExpenses(supplierRepository, expenseRepository);
				recipeSeeder.seedAll();
			} catch (Exception e) {
				System.err.println("Inventory data initialization skipped: " + e.getMessage());
			}
		};
	}

	private void seedIngredientsIdempotently(IngredientRepository repository) {
		List<SeedIngredient> seeds = List.of(
			// Existing 6 core ingredients
			ing("ING-COFFEE", "Hạt cà phê Arabica rang mộc", "g", "5000", "1000", "350"),
			ing("ING-TEA", "Trà Oolong nướng nguyên lá", "g", "3000", "500", "420"),
			ing("ING-MILK", "Sữa tươi thanh trùng", "ml", "25000", "3000", "38"),
			ing("ING-PEARL", "Trân châu đen đường đen", "g", "4000", "800", "95"),
			ing("ING-SYRUP", "Syrup đào & cam sả", "ml", "4000", "600", "120"),
			ing("ING-CUP", "Ly nhựa L 700ml kèm nắp", "ly", "600", "100", "900"),

			// Cup sizes XL & 2XL
			ing("ING-CUP-XL", "Ly nhựa XL 1000ml kèm nắp", "ly", "500", "100", "1200"),
			ing("ING-CUP-2XL", "Ly nhựa 2XL 1300ml kèm nắp", "ly", "400", "80", "1500"),

			// Trà sữa nền & cốt trà
			ing("ING-TS-LAI", "Trà sữa Lài", "ml", "25000", "3000", "45"),
			ing("ING-TS-NV", "Trà sữa Nguyên Vị", "ml", "25000", "3000", "45"),
			ing("ING-TS-OLONG", "Trà sữa Ô Long", "ml", "25000", "3000", "50"),
			ing("ING-COT-LAI", "Cốt Trà Lài / Trà xanh", "ml", "25000", "4000", "25"),
			ing("ING-COT-HONG", "Cốt Hồng Trà", "ml", "20000", "3000", "25"),
			ing("ING-COT-BIDAO", "Cốt Bí Đao", "ml", "15000", "2500", "35"),

			// Đường & tạo ngọt
			ing("ING-SUGAR-WATER", "Đường nước / Đường trắng", "ml", "12000", "1500", "30"),
			ing("ING-BROWN-SUGAR", "Nước đường đen", "ml", "8000", "1200", "55"),
			ing("ING-SUGAR-BUM", "Đường pha Latte (bum)", "bum", "1000", "150", "300"),

			// Chanh, Syrup, Sốt, Mứt trái cây
			ing("ING-LEMON", "Cốt chanh tươi", "ml", "5000", "800", "60"),
			ing("ING-ALMOND", "Syrup Hạnh nhân", "ml", "3000", "500", "140"),
			ing("ING-SYRUP-VAI", "Syrup Vải", "ml", "4000", "600", "120"),
			ing("ING-CHOCO-RING", "Sốt Socola thành ly", "vòng", "500", "80", "1500"),
			ing("ING-SAUCE-DAU", "Sốt Dâu quanh ly", "ml", "5000", "800", "110"),
			ing("ING-SAUCE-XOAI", "Sốt Xoài quanh ly", "ml", "5000", "800", "110"),
			ing("ING-JAM-CHANHDAY", "Mứt Chanh Dây", "ml", "5000", "800", "120"),
			ing("ING-JAM-XOAI", "Mứt Xoài", "ml", "5000", "800", "120"),
			ing("ING-JAM-DAU", "Mứt Dâu", "ml", "5000", "800", "120"),
			ing("ING-JAM-MANGCAU", "Mứt Mãng Cầu", "ml", "5000", "800", "130"),
			ing("ING-JAM-OI", "Mứt Ổi", "ml", "5000", "800", "120"),
			ing("ING-JAM-KIWI", "Mứt Kiwi", "ml", "5000", "800", "130"),

			// Nước, Khoai môn, Trái cây, Bột
			ing("ING-WATER", "Nước lọc tinh khiết", "ml", "50000", "5000", "2"),
			ing("ING-TARO", "Khoai môn nghiền", "g", "12000", "1500", "90"),
			ing("ING-STRAWBERRY", "Dâu sấy / Trái dâu", "trái", "500", "60", "2500"),
			ing("ING-RAMBUTAN", "Trái chôm chôm", "trái", "400", "50", "2000"),
			ing("ING-MATCHA-PWD", "Bột Matcha Uji Nhật Bản", "g", "2000", "300", "850"),
			ing("ING-COCONUT", "Cốt dừa béo", "ml", "5000", "800", "80"),
			ing("ING-AVOCADO", "Bơ sáp Đắk Lắk", "g", "6000", "1000", "90"),
			ing("ING-ORANGE", "Cam vàng ép tươi", "ml", "10000", "1500", "65"),

			// Topping chuẩn quán
			ing("ING-TC-TRANG", "Trân châu trắng 3Q", "vá", "500", "80", "2500"),
			ing("ING-TC-DEN", "Trân châu đen", "vá", "500", "80", "2000"),
			ing("ING-TC-HK", "Trân châu hoàng kim", "vá", "400", "60", "2500"),
			ing("ING-TC-KM", "Trân châu khoai môn", "vá", "400", "60", "2500"),
			ing("ING-THACH-CF", "Thạch cà phê", "vá", "400", "60", "2000"),
			ing("ING-THACH-DUA", "Thạch dừa", "vá", "400", "60", "2000"),
			ing("ING-THACH-PM", "Thạch siêu phô mai", "viên", "300", "50", "3000"),
			ing("ING-PUDDING", "Pudding trứng", "viên", "500", "80", "1500"),
			ing("ING-SUONG-SAO", "Sương sáo", "phần", "400", "60", "2500"),
			ing("ING-PM-TUOI", "Phô mai tươi", "phần", "300", "50", "4000"),
			ing("ING-PM-MAN", "Phô mai mặn", "viên", "300", "50", "3500"),
			ing("ING-FLAN", "Bánh Flan", "cái", "200", "30", "5000"),
			ing("ING-CU-NANG", "Hạt thuỷ tinh củ năng", "vá", "300", "50", "3000"),
			ing("ING-KEM-TIRA", "Kem Tiramisu / Kem sữa", "vá", "400", "60", "4500")
		);

		for (SeedIngredient s : seeds) {
			if (repository.findByCode(s.code()).isEmpty()) {
				repository.save(new Ingredient(
					null,
					s.code(),
					s.name(),
					s.unit(),
					new BigDecimal(s.stock()),
					new BigDecimal(s.threshold()),
					new BigDecimal(s.cost()),
					true
				));
			}
		}
	}

	private void seedSuppliersAndExpenses(
		SupplierRepository supplierRepository,
		ExpenseRepository expenseRepository
	) {
		if (supplierRepository.count() == 0) {
			Supplier s1 = supplierRepository.save(new Supplier(null, "Cà Phê Cao Nguyên Đà Lạt", "Anh Minh", "0908111222", "caonguyen@coffee.vn", "TP. Đà Lạt, Lâm Đồng"));
			supplierRepository.save(new Supplier(null, "Công ty Sữa & Nguyên liệu F&B", "Chị Lan", "0909333444", "sales@fnbmilk.vn", "Quận Tân Bình, TP.HCM"));

			if (expenseRepository.count() == 0) {
				expenseRepository.save(new Expense(null, "Nhập lô hạt Arabica đầu tháng", "INGREDIENT", new BigDecimal("1750000"), "TRANSFER", s1.getId(), s1.getName(), 1L, "Hạt cà phê Arabica rang mộc", new BigDecimal("5000")));
				expenseRepository.save(new Expense(null, "Tiền điện nước vận hành quán", "UTILITY", new BigDecimal("850000"), "CASH", null, null, null, null, null));
			}
		}
	}

	private SeedIngredient ing(String code, String name, String unit, String stock, String threshold, String cost) {
		return new SeedIngredient(code, name, unit, stock, threshold, cost);
	}

	private record SeedIngredient(String code, String name, String unit, String stock, String threshold, String cost) {}
}
