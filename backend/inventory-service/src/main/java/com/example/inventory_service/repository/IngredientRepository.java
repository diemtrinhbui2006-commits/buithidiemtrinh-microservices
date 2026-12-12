package com.example.inventory_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory_service.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	Optional<Ingredient> findByCode(String code);
	List<Ingredient> findByNameContainingIgnoreCase(String name);

	@Query("SELECT i FROM Ingredient i WHERE i.currentStock <= i.minThreshold")
	List<Ingredient> findLowStockIngredients();
}
