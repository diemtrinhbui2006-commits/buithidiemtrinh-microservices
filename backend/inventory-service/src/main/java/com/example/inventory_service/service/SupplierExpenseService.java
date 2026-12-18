package com.example.inventory_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.inventory_service.dto.SupplierExpenseDto;
import com.example.inventory_service.entity.Expense;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.entity.Supplier;
import com.example.inventory_service.exception.BusinessException;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.repository.ExpenseRepository;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import com.example.inventory_service.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierExpenseService {

	private final SupplierRepository supplierRepository;
	private final ExpenseRepository expenseRepository;
	private final IngredientRepository ingredientRepository;
	private final InventoryTransactionRepository transactionRepository;

	public SupplierExpenseService(
		SupplierRepository supplierRepository,
		ExpenseRepository expenseRepository,
		IngredientRepository ingredientRepository,
		InventoryTransactionRepository transactionRepository
	) {
		this.supplierRepository = supplierRepository;
		this.expenseRepository = expenseRepository;
		this.ingredientRepository = ingredientRepository;
		this.transactionRepository = transactionRepository;
	}

	public List<Supplier> getAllSuppliers() {
		return supplierRepository.findAllByOrderByIdDesc();
	}

	public Supplier createSupplier(SupplierExpenseDto.SupplierRequest request) {
		Supplier supplier = new Supplier(
			null,
			request.name().trim(),
			request.contactName(),
			request.phone(),
			request.email(),
			request.address()
		);
		return supplierRepository.save(supplier);
	}

	public Supplier updateSupplier(Long id, SupplierExpenseDto.SupplierRequest request) {
		Supplier supplier = supplierRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp ID: " + id));
		supplier.setName(request.name().trim());
		supplier.setContactName(request.contactName());
		supplier.setPhone(request.phone());
		supplier.setEmail(request.email());
		supplier.setAddress(request.address());
		return supplierRepository.save(supplier);
	}

	public void deleteSupplier(Long id) {
		Supplier supplier = supplierRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp ID: " + id));
		supplierRepository.delete(supplier);
	}

	public List<Expense> getAllExpenses() {
		return expenseRepository.findAllByOrderByIncurredAtDesc();
	}

	@Transactional
	public Expense createExpense(SupplierExpenseDto.ExpenseRequest request) {
		String supplierName = null;
		if (request.supplierId() != null) {
			Supplier supplier = supplierRepository.findById(request.supplierId())
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp ID: " + request.supplierId()));
			supplierName = supplier.getName();
		}

		String ingredientName = null;
		if (request.ingredientId() != null) {
			Ingredient ingredient = ingredientRepository.findById(request.ingredientId())
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu ID: " + request.ingredientId()));
			ingredientName = ingredient.getName();

			if (request.stockQuantity() != null && request.stockQuantity().compareTo(BigDecimal.ZERO) > 0) {
				ingredient.setCurrentStock(ingredient.getCurrentStock().add(request.stockQuantity()));
				ingredient.setUpdatedAt(LocalDateTime.now());
				ingredientRepository.save(ingredient);

				transactionRepository.save(new InventoryTransaction(
					null,
					ingredient,
					"IMPORT",
					request.stockQuantity(),
					"EXP-" + (System.currentTimeMillis() % 1000000),
					"Nhập kho từ phiếu chi: " + request.description().trim()
				));
			} else if (request.stockQuantity() != null && request.stockQuantity().compareTo(BigDecimal.ZERO) < 0) {
				throw new BusinessException("Số lượng nhập kho phải > 0");
			}
		}

		Expense expense = new Expense(
			null,
			request.description().trim(),
			request.category() != null && !request.category().isBlank() ? request.category().toUpperCase() : "INGREDIENT",
			request.amount(),
			request.paymentMethod() != null && !request.paymentMethod().isBlank() ? request.paymentMethod().toUpperCase() : "CASH",
			request.supplierId(),
			supplierName,
			request.ingredientId(),
			ingredientName,
			request.stockQuantity()
		);
		return expenseRepository.save(expense);
	}
}
