package com.example.inventory_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory_service.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	Optional<Ingredient> findByCode(String code);
	List<Ingredient> findByNameContainingIgnoreCase(String name);

	@Query("SELECT i FROM Ingredient i WHERE i.currentStock <= i.minThreshold")
	List<Ingredient> findLowStockIngredients();

	@Query("""
		SELECT i FROM Ingredient i
		WHERE (:name IS NULL OR :name = ''
		       OR LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%'))
		       OR LOWER(i.code) LIKE LOWER(CONCAT('%', :name, '%')))
		  AND (:active IS NULL OR i.active = :active)
		  AND (:lowStock IS NULL OR :lowStock = FALSE OR i.currentStock <= i.minThreshold)
	""")
	Page<Ingredient> filterIngredients(
		@Param("name") String name,
		@Param("active") Boolean active,
		@Param("lowStock") Boolean lowStock,
		Pageable pageable
	);
}
