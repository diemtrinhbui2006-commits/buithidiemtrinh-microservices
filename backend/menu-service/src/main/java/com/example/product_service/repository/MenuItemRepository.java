package com.example.product_service.repository;

import java.util.List;

import com.example.product_service.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
	List<MenuItem> findByCategoryId(Long categoryId);
	List<MenuItem> findByNameContainingIgnoreCase(String name);
	List<MenuItem> findByIsAvailableTrue();

	@Query("""
		SELECT m FROM MenuItem m
		WHERE (:name IS NULL OR :name = '' OR LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')))
		  AND (:categoryId IS NULL OR m.category.id = :categoryId)
		  AND (:available IS NULL OR m.isAvailable = :available)
	""")
	Page<MenuItem> filterMenuItems(
		@Param("name") String name,
		@Param("categoryId") Long categoryId,
		@Param("available") Boolean available,
		Pageable pageable
	);
}
