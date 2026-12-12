package com.example.inventory_service.repository;

import java.util.List;

import com.example.inventory_service.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
	boolean existsByReferenceCodeAndTransactionType(String referenceCode, String transactionType);
	List<InventoryTransaction> findTop50ByOrderByCreatedAtDesc();
}
