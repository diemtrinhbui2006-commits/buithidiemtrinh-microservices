package com.example.inventory_service.repository;

import java.util.List;

import com.example.inventory_service.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
	List<Expense> findAllByOrderByIncurredAtDesc();
}
