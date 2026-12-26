package com.example.inventory_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory_service.entity.DrinkRecipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DrinkRecipeRepository extends JpaRepository<DrinkRecipe, Long> {

	boolean existsByDrinkNameIgnoreCaseAndSizeIgnoreCase(String drinkName, String size);

	Optional<DrinkRecipe> findFirstByDrinkNameIgnoreCaseAndSizeIgnoreCaseAndActiveTrue(String drinkName, String size);

	Optional<DrinkRecipe> findFirstByMenuItemIdAndSizeIgnoreCaseAndActiveTrue(Long menuItemId, String size);

	List<DrinkRecipe> findAllByDrinkNameIgnoreCaseAndActiveTrueOrderByIdAsc(String drinkName);

	@Query("""
		SELECT r FROM DrinkRecipe r
		WHERE (:q IS NULL OR :q = '' OR LOWER(r.drinkName) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(r.categoryGroup) LIKE LOWER(CONCAT('%', :q, '%')))
		  AND (:size IS NULL OR :size = '' OR UPPER(r.size) = UPPER(:size))
		  AND (:group IS NULL OR :group = '' OR LOWER(r.categoryGroup) = LOWER(:group))
		ORDER BY r.categoryGroup ASC, r.drinkName ASC, r.cupVolumeMl ASC, r.id ASC
	""")
	List<DrinkRecipe> searchRecipes(
		@Param("q") String q,
		@Param("size") String size,
		@Param("group") String group
	);
}
