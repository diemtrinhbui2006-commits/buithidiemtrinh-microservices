package com.example.inventory_service;

import java.math.BigDecimal;

import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.repository.IngredientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initInventoryDatabase(IngredientRepository repository) {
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
			} catch (Exception e) {
				System.err.println("Inventory data initialization skipped: " + e.getMessage());
			}
		};
	}
}
