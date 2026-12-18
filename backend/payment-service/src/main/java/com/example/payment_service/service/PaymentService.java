package com.example.payment_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.example.payment_service.client.OrderClient;
import com.example.payment_service.dto.OrderSummaryResponse;
import com.example.payment_service.dto.PaymentCompletedEvent;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.exception.BusinessException;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.messaging.PaymentEventProducer;
import com.example.payment_service.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

	private static final Set<String> ALLOWED_METHODS = Set.of("CASH", "VNPAY_QR", "MOMO_QR", "CARD");

	private final PaymentRepository paymentRepository;
	private final OrderClient orderClient;
	private final PaymentEventProducer paymentEventProducer;
	private final PromotionService promotionService;
	private final CustomerLoyaltyService customerLoyaltyService;

	public PaymentService(
		PaymentRepository paymentRepository,
		OrderClient orderClient,
		PaymentEventProducer paymentEventProducer,
		PromotionService promotionService,
		CustomerLoyaltyService customerLoyaltyService
	) {
		this.paymentRepository = paymentRepository;
		this.orderClient = orderClient;
		this.paymentEventProducer = paymentEventProducer;
		this.promotionService = promotionService;
		this.customerLoyaltyService = customerLoyaltyService;
	}

	public PaymentResponse toResponse(Payment payment) {
		return new PaymentResponse(
			payment.getId(),
			payment.getPaymentCode(),
			payment.getOrderId(),
			payment.getOrderCode(),
			payment.getAmount(),
			payment.getPaymentMethod(),
			payment.getStatus(),
			payment.getNote(),
			payment.getPaidAt(),
			payment.getCreatedAt(),
			payment.getSubtotal() != null ? payment.getSubtotal() : payment.getAmount(),
			payment.getDiscount() != null ? payment.getDiscount() : BigDecimal.ZERO,
			payment.getPromotionCode(),
			payment.getCustomerId()
		);
	}

	public List<PaymentResponse> getAll(String status) {
		List<Payment> list = (status != null && !status.isBlank())
			? paymentRepository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase())
			: paymentRepository.findByOrderByCreatedAtDesc();
		return list.stream().map(this::toResponse).toList();
	}

	public PaymentResponse getById(Long id) {
		Payment payment = paymentRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán với ID: " + id));
		return toResponse(payment);
	}

	public PaymentResponse getByOrderId(Long orderId) {
		Payment payment = paymentRepository.findByOrderId(orderId)
			.orElseThrow(() -> new ResourceNotFoundException("Chưa có giao dịch thanh toán cho đơn hàng ID: " + orderId));
		return toResponse(payment);
	}

	public Page<PaymentResponse> filterAndPage(
		String status,
		String method,
		String keyword,
		int page,
		int size
	) {
		PageRequest pageable = PageRequest.of(
			Math.max(0, page),
			Math.min(Math.max(1, size), 100),
			Sort.by(Sort.Direction.DESC, "createdAt")
		);
		return paymentRepository.filterPayments(status, method, keyword, pageable)
			.map(this::toResponse);
	}

	public Map<String, Object> getSummary() {
		List<Payment> all = paymentRepository.findAll();
		BigDecimal totalPaid = BigDecimal.ZERO;
		BigDecimal totalRefunded = BigDecimal.ZERO;
		long paidCount = 0;
		long refundedCount = 0;

		for (Payment p : all) {
			if ("PAID".equalsIgnoreCase(p.getStatus())) {
				totalPaid = totalPaid.add(p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO);
				paidCount++;
			} else if ("REFUNDED".equalsIgnoreCase(p.getStatus())) {
				totalRefunded = totalRefunded.add(p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO);
				refundedCount++;
			}
		}

		Map<String, Object> summary = new LinkedHashMap<>();
		summary.put("totalTransactions", all.size());
		summary.put("paidCount", paidCount);
		summary.put("refundedCount", refundedCount);
		summary.put("totalPaidAmount", totalPaid);
		summary.put("totalRefundedAmount", totalRefunded);
		return summary;
	}

	// Nghiep vu Thanh toan:
	// 1. Dong bo (RestClient): Kiem tra don hang va so tien tu Order Service
	// 2. Luu giao dich thanh toan vao payment_db
	// 3. Bat dong bo (RabbitMQ): Gui PaymentCompletedEvent de Order Service cap nhat trang thai don & giai phong ban
	@Transactional
	public PaymentResponse processPayment(PaymentRequest request) {
		String method = request.paymentMethod().trim().toUpperCase();
		if (!ALLOWED_METHODS.contains(method)) {
			throw new BusinessException("Phương thức thanh toán không hợp lệ (chấp nhận: CASH, VNPAY_QR, MOMO_QR, CARD)");
		}

		if (paymentRepository.existsByOrderIdAndStatus(request.orderId(), "PAID")) {
			throw new BusinessException("Đơn hàng ID=" + request.orderId() + " đã được thanh toán trước đó!");
		}

		OrderSummaryResponse order = orderClient.getOrderById(request.orderId());
		if (order == null) {
			throw new ResourceNotFoundException("Không tìm thấy đơn hàng ID: " + request.orderId());
		}
		if ("CANCELLED".equalsIgnoreCase(order.status())) {
			throw new BusinessException("Không thể thanh toán cho đơn hàng đã bị hủy!");
		}
		if ("COMPLETED".equalsIgnoreCase(order.status())) {
			throw new BusinessException("Đơn hàng " + order.orderCode() + " đã hoàn tất trước đó!");
		}
		if (order.totalAmount() == null || order.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException("Tổng tiền đơn hàng không hợp lệ!");
		}

		Long resolvedOrderId = order.resolvedOrderId(request.orderId());
		BigDecimal subtotal = order.totalAmount();
		BigDecimal discount = BigDecimal.ZERO;
		String promoCode = null;
		if (request.promotionCode() != null && !request.promotionCode().isBlank()) {
			promoCode = request.promotionCode().trim().toUpperCase();
			discount = promotionService.validateAndConsume(promoCode, subtotal);
		}
		BigDecimal finalAmount = subtotal.subtract(discount).max(BigDecimal.ZERO);

		LocalDateTime now = LocalDateTime.now();
		Payment payment = new Payment();
		payment.setPaymentCode("PAY-" + System.currentTimeMillis() % 1000000);
		payment.setOrderId(resolvedOrderId);
		payment.setOrderCode(order.orderCode());
		payment.setSubtotal(subtotal);
		payment.setDiscount(discount);
		payment.setPromotionCode(promoCode);
		payment.setCustomerId(request.customerId());
		payment.setAmount(finalAmount);
		payment.setPaymentMethod(method);
		payment.setStatus("PAID");
		payment.setNote(request.note());
		payment.setPaidAt(now);
		payment.setCreatedAt(now);

		Payment saved = paymentRepository.save(payment);

		if (request.customerId() != null) {
			customerLoyaltyService.awardPointsForPurchase(
				request.customerId(),
				saved.getAmount(),
				saved.getPaymentCode()
			);
		}

		paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(
			saved.getId(),
			saved.getPaymentCode(),
			saved.getOrderId(),
			saved.getOrderCode(),
			saved.getAmount(),
			saved.getPaymentMethod(),
			saved.getStatus(),
			saved.getPaidAt()
		));

		return toResponse(saved);
	}

	@Transactional
	public PaymentResponse refundPayment(Long id, String note) {
		Payment existing = paymentRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán với ID: " + id));
		if ("REFUNDED".equalsIgnoreCase(existing.getStatus())) {
			throw new BusinessException("Giao dịch này đã được hoàn tiền trước đó!");
		}

		existing.setStatus("REFUNDED");
		if (note != null && !note.isBlank()) {
			existing.setNote(note.trim());
		}
		Payment saved = paymentRepository.save(existing);

		paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(
			saved.getId(),
			saved.getPaymentCode(),
			saved.getOrderId(),
			saved.getOrderCode(),
			saved.getAmount(),
			saved.getPaymentMethod(),
			saved.getStatus(),
			LocalDateTime.now()
		));

		return toResponse(saved);
	}
}
