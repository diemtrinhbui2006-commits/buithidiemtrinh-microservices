package com.example.payment_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.payment_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
	Optional<Customer> findByPhone(String phone);
	List<Customer> findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(String name, String phone);
	List<Customer> findAllByOrderByIdDesc();
}
