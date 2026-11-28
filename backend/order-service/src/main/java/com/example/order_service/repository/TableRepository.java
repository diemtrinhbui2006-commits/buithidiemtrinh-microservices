package com.example.order_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.order_service.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TableRepository extends JpaRepository<DiningTable, Long> {
	Optional<DiningTable> findByTableNumber(Integer tableNumber);
	List<DiningTable> findByStatus(String status);
}
