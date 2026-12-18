package com.example.inventory_service;

import java.math.BigDecimal;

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
		ExpenseRepository expenseRepository
	) {
		return args -> {
			try {
				if (repository.count() == 0) {
					repository.save(new Ingredient(null, "ING-COFFEE", "Hạt cà phê Arabica rang mộc", "g", new BigDecimal("5000"), new BigDecimal("1000"), new BigDecimal("350"), true));
					repository.save(new Ingredient(null, "ING-TEA", "Trà Oolong nướng nguyên lá", "g", new BigDecimal("3000"), new BigDecimal("500"), new BigDecimal("420"), true));
					repository.save(new Ingredient(null, "ING-MILK", "Sữa tươi thanh trùng", "ml", new BigDecimal("12000"), new BigDecimal("2000"), new BigDecimal("38"), true));
					repository.save(new Ingredient(null, "ING-PEARL", "Trân châu đen đường đen", "g", new BigDecimal("4000"), new BigDecimal("800"), new BigDecimal("95"), true));
					repository.save(new Ingredient(null, "ING-SYRUP", "Syrup đào & cam sả", "ml", new BigDecimal("2500"), new BigDecimal("500"), new BigDecimal("120"), true));
					repository.save(new Ingredient(null, "ING-CUP", "Ly nhựa PP 500ml kèm nắp", "ly", new BigDecimal("500"), new BigDecimal("100"), new BigDecimal("900"), true));
				}

				if (supplierRepository.count() == 0) {
					Supplier s1 = supplierRepository.save(new Supplier(null, "Cà Phê Cao Nguyên Đà Lạt", "Anh Minh", "0908111222", "caonguyen@coffee.vn", "TP. Đà Lạt, Lâm Đồng"));
					supplierRepository.save(new Supplier(null, "Công ty Sữa & Nguyên liệu F&B", "Chị Lan", "0909333444", "sales@fnbmilk.vn", "Quận Tân Bình, TP.HCM"));

					if (expenseRepository.count() == 0) {
						expenseRepository.save(new Expense(null, "Nhập lô hạt Arabica đầu tháng", "INGREDIENT", new BigDecimal("1750000"), "TRANSFER", s1.getId(), s1.getName(), 1L, "Hạt cà phê Arabica rang mộc", new BigDecimal("5000")));
						expenseRepository.save(new Expense(null, "Tiền điện nước vận hành quán", "UTILITY", new BigDecimal("850000"), "CASH", null, null, null, null, null));
					}
				}
			} catch (Exception e) {
				System.err.println("Inventory data initialization skipped: " + e.getMessage());
			}
		};
	}
}
