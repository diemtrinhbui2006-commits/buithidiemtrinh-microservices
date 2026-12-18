package com.example.payment_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.payment_service.dto.CustomerLoyaltyDto;
import com.example.payment_service.entity.Customer;
import com.example.payment_service.entity.LoyaltyEntry;
import com.example.payment_service.entity.LoyaltyReward;
import com.example.payment_service.exception.BusinessException;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.repository.CustomerRepository;
import com.example.payment_service.repository.LoyaltyEntryRepository;
import com.example.payment_service.repository.LoyaltyRewardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerLoyaltyService {

	private final CustomerRepository customerRepository;
	private final LoyaltyRewardRepository rewardRepository;
	private final LoyaltyEntryRepository entryRepository;

	public CustomerLoyaltyService(
		CustomerRepository customerRepository,
		LoyaltyRewardRepository rewardRepository,
		LoyaltyEntryRepository entryRepository
	) {
		this.customerRepository = customerRepository;
		this.rewardRepository = rewardRepository;
		this.entryRepository = entryRepository;
	}

	public List<Customer> listCustomers(String keyword) {
		if (keyword != null && !keyword.isBlank()) {
			String q = keyword.trim();
			return customerRepository.findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(q, q);
		}
		return customerRepository.findAllByOrderByIdDesc();
	}

	public Customer createCustomer(CustomerLoyaltyDto.CustomerRequest request) {
		String phone = request.phone().trim();
		if (customerRepository.findByPhone(phone).isPresent()) {
			throw new BusinessException("Số điện thoại '" + phone + "' đã được đăng ký thành viên!");
		}
		Customer customer = new Customer(null, request.name().trim(), phone, request.email(), 0, "SILVER");
		return customerRepository.save(customer);
	}

	public Customer updateCustomer(Long id, CustomerLoyaltyDto.CustomerRequest request) {
		Customer existing = customerRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + id));
		String phone = request.phone().trim();
		customerRepository.findByPhone(phone)
			.filter(other -> !other.getId().equals(id))
			.ifPresent(other -> {
				throw new BusinessException("Số điện thoại '" + phone + "' đã thuộc về khách hàng khác!");
			});
		existing.setName(request.name().trim());
		existing.setPhone(phone);
		existing.setEmail(request.email());
		return customerRepository.save(existing);
	}

	public Map<String, Object> getCustomerLoyalty(Long id) {
		Customer customer = customerRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + id));
		List<LoyaltyEntry> history = entryRepository.findByCustomerIdOrderByCreatedAtDesc(id);
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("customer", customer);
		result.put("entries", history);
		return result;
	}

	@Transactional
	public Customer awardPointsForPurchase(Long customerId, BigDecimal amountPaid, String paymentCode) {
		Customer customer = customerRepository.findById(customerId)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + customerId));
		int pointsEarned = amountPaid.divide(BigDecimal.valueOf(10000), 0, RoundingMode.FLOOR).intValue();
		if (pointsEarned <= 0) {
			return customer;
		}
		customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsEarned);
		customer.setTier(resolveTier(customer.getLoyaltyPoints()));
		Customer saved = customerRepository.save(customer);

		entryRepository.save(new LoyaltyEntry(
			null,
			saved.getId(),
			saved.getName(),
			pointsEarned,
			"EARN",
			paymentCode,
			"Tích điểm thanh toán hóa đơn " + paymentCode
		));
		return saved;
	}

	@Transactional
	public Map<String, Object> redeemPoints(Long customerId, CustomerLoyaltyDto.RedeemPointsRequest request) {
		Customer customer = customerRepository.findById(customerId)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + customerId));
		if (customer.getLoyaltyPoints() < request.points()) {
			throw new BusinessException("Khách hàng chỉ có " + customer.getLoyaltyPoints() + " điểm, không đủ để đổi!");
		}
		customer.setLoyaltyPoints(customer.getLoyaltyPoints() - request.points());
		customer.setTier(resolveTier(customer.getLoyaltyPoints()));
		Customer saved = customerRepository.save(customer);

		LoyaltyEntry entry = entryRepository.save(new LoyaltyEntry(
			null,
			saved.getId(),
			saved.getName(),
			-request.points(),
			"REDEEM",
			"RDM-" + (System.currentTimeMillis() % 1000000),
			request.note() != null && !request.note().isBlank() ? request.note().trim() : "Đổi điểm thành viên"
		));
		return Map.of("customer", saved, "entry", entry);
	}

	@Transactional
	public Map<String, Object> redeemReward(Long customerId, Long rewardId) {
		Customer customer = customerRepository.findById(customerId)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + customerId));
		LoyaltyReward reward = rewardRepository.findById(rewardId)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phần thưởng ID: " + rewardId));

		if (!Boolean.TRUE.equals(reward.getActive())) {
			throw new BusinessException("Phần thưởng này hiện đang tạm khóa!");
		}
		if (customer.getLoyaltyPoints() < reward.getPointsRequired()) {
			throw new BusinessException("Cần " + reward.getPointsRequired() + " điểm (hiện có " + customer.getLoyaltyPoints() + " điểm)");
		}

		customer.setLoyaltyPoints(customer.getLoyaltyPoints() - reward.getPointsRequired());
		customer.setTier(resolveTier(customer.getLoyaltyPoints()));
		Customer saved = customerRepository.save(customer);

		LoyaltyEntry entry = entryRepository.save(new LoyaltyEntry(
			null,
			saved.getId(),
			saved.getName(),
			-reward.getPointsRequired(),
			"REDEEM",
			reward.getCode(),
			"Đổi ưu đãi: " + reward.getName()
		));
		return Map.of("customer", saved, "reward", reward, "entry", entry);
	}

	public List<LoyaltyReward> listRewards() {
		return rewardRepository.findAllByOrderByPointsRequiredAsc();
	}

	public LoyaltyReward createReward(CustomerLoyaltyDto.RewardRequest request) {
		String code = request.code().trim().toUpperCase();
		if (rewardRepository.findByCodeIgnoreCase(code).isPresent()) {
			throw new BusinessException("Mã ưu đãi '" + code + "' đã tồn tại!");
		}
		LoyaltyReward reward = new LoyaltyReward(
			null,
			code,
			request.name().trim(),
			request.pointsRequired(),
			request.discountAmount(),
			request.description(),
			request.active()
		);
		return rewardRepository.save(reward);
	}

	public List<LoyaltyEntry> getRecentEntries() {
		return entryRepository.findTop50ByOrderByCreatedAtDesc();
	}

	private String resolveTier(int points) {
		if (points >= 300) {
			return "DIAMOND";
		}
		if (points >= 100) {
			return "GOLD";
		}
		return "SILVER";
	}
}
