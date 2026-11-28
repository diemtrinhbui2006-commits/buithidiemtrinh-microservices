package com.example.product_service.repository;

import java.util.List;

import com.example.product_service.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
	List<MenuItem> findByCategoryId(Long categoryId);
	List<MenuItem> findByNameContainingIgnoreCase(String name);
	List<MenuItem> findByIsAvailableTrue();
}
