package com.example.payment_service.controller;

import java.util.List;
import java.util.Map;

import com.example.payment_service.dto.CustomerLoyaltyDto;
import com.example.payment_service.entity.Customer;
import com.example.payment_service.entity.LoyaltyEntry;
import com.example.payment_service.entity.LoyaltyReward;
import com.example.payment_service.service.CustomerLoyaltyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CustomerLoyaltyController {

	private final CustomerLoyaltyService service;

	public CustomerLoyaltyController(CustomerLoyaltyService service) {
		this.service = service;
	}

	@GetMapping("/customers")
	public List<Customer> listCustomers(@RequestParam(required = false) String keyword) {
		return service.listCustomers(keyword);
	}

	@PostMapping("/customers")
	public ResponseEntity<Customer> createCustomer(@Valid @RequestBody CustomerLoyaltyDto.CustomerRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createCustomer(request));
	}

	@PutMapping("/customers/{id}")
	public Customer updateCustomer(
		@PathVariable Long id,
		@Valid @RequestBody CustomerLoyaltyDto.CustomerRequest request
	) {
		return service.updateCustomer(id, request);
	}

	@GetMapping("/customers/{id}/loyalty")
	public Map<String, Object> getCustomerLoyalty(@PathVariable Long id) {
		return service.getCustomerLoyalty(id);
	}

	@PostMapping("/customers/{id}/loyalty/redeem")
	public Map<String, Object> redeemPoints(
		@PathVariable Long id,
		@Valid @RequestBody CustomerLoyaltyDto.RedeemPointsRequest request
	) {
		return service.redeemPoints(id, request);
	}

	@PostMapping("/customers/{id}/loyalty/redeem-reward")
	public Map<String, Object> redeemReward(
		@PathVariable Long id,
		@Valid @RequestBody CustomerLoyaltyDto.RedeemRewardRequest request
	) {
		return service.redeemReward(id, request.rewardId());
	}

	@GetMapping("/rewards")
	public List<LoyaltyReward> listRewards() {
		return service.listRewards();
	}

	@PostMapping("/rewards")
	public ResponseEntity<LoyaltyReward> createReward(@Valid @RequestBody CustomerLoyaltyDto.RewardRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createReward(request));
	}

	@GetMapping("/loyalty/entries")
	public List<LoyaltyEntry> getRecentEntries() {
		return service.getRecentEntries();
	}
}
