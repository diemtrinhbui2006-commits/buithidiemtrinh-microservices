package com.example.order_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.order_service.dto.ShiftDto;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.WorkShift;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.WorkShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkShiftService {

	private final WorkShiftRepository shiftRepository;
	private final OrderRepository orderRepository;

	public WorkShiftService(WorkShiftRepository shiftRepository, OrderRepository orderRepository) {
		this.shiftRepository = shiftRepository;
		this.orderRepository = orderRepository;
	}

	public List<WorkShift> getAllShifts() {
		return shiftRepository.findAllByOrderByOpenedAtDesc();
	}

	public Map<String, Object> getCurrentShiftState() {
		return shiftRepository.findFirstByStatusOrderByOpenedAtDesc("OPEN")
			.<Map<String, Object>>map(shift -> Map.of("hasOpenShift", true, "shift", shift))
			.orElseGet(() -> Map.of("hasOpenShift", false));
	}

	@Transactional
	public WorkShift openShift(ShiftDto.OpenShiftRequest request) {
		if (shiftRepository.findFirstByStatusOrderByOpenedAtDesc("OPEN").isPresent()) {
			throw new BusinessException("Đang có ca làm việc mở. Vui lòng chốt ca hiện tại trước khi mở ca mới!");
		}
		String username = (request.staffUsername() != null && !request.staffUsername().isBlank())
			? request.staffUsername().trim()
			: "staff";
		String staffName = (request.staffName() != null && !request.staffName().isBlank())
			? request.staffName().trim()
			: "Nhân viên thu ngân";

		WorkShift shift = new WorkShift(
			null,
			username,
			staffName,
			LocalDateTime.now(),
			null,
			request.openingCash(),
			request.openingCash(),
			null,
			"OPEN",
			request.note()
		);
		return shiftRepository.save(shift);
	}

	@Transactional
	public WorkShift closeShift(Long id, ShiftDto.CloseShiftRequest request) {
		WorkShift shift = shiftRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ca làm việc ID: " + id));
		if (!"OPEN".equalsIgnoreCase(shift.getStatus())) {
			throw new BusinessException("Ca làm việc này đã được chốt trước đó!");
		}

		LocalDateTime closedAt = LocalDateTime.now();
		List<Order> shiftOrders = orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(shift.getOpenedAt(), closedAt);
		BigDecimal shiftRevenue = shiftOrders.stream()
			.filter(o -> !"CANCELLED".equalsIgnoreCase(o.getStatus()))
			.map(Order::getTotalAmount)
			.reduce(BigDecimal.ZERO, BigDecimal::add);

		shift.setClosedAt(closedAt);
		shift.setExpectedCash(shift.getOpeningCash().add(shiftRevenue));
		shift.setClosingCash(request.closingCash());
		shift.setStatus("CLOSED");
		if (request.note() != null && !request.note().isBlank()) {
			shift.setNote(request.note());
		}
		return shiftRepository.save(shift);
	}

	public Map<String, Object> getDailyReport(Long id) {
		WorkShift shift = shiftRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ca làm việc ID: " + id));

		LocalDateTime endTime = shift.getClosedAt() != null ? shift.getClosedAt() : LocalDateTime.now();
		List<Order> orders = orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(shift.getOpenedAt(), endTime);

		long totalOrders = orders.size();
		long completedOrders = orders.stream().filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus())).count();
		long cancelledOrders = orders.stream().filter(o -> "CANCELLED".equalsIgnoreCase(o.getStatus())).count();
		BigDecimal totalRevenue = orders.stream()
			.filter(o -> !"CANCELLED".equalsIgnoreCase(o.getStatus()))
			.map(Order::getTotalAmount)
			.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal expectedCash = shift.getOpeningCash().add(totalRevenue);
		BigDecimal cashDifference = shift.getClosingCash() != null
			? shift.getClosingCash().subtract(expectedCash)
			: BigDecimal.ZERO;

		Map<String, Object> report = new LinkedHashMap<>();
		report.put("shift", shift);
		report.put("totalOrders", totalOrders);
		report.put("completedOrders", completedOrders);
		report.put("cancelledOrders", cancelledOrders);
		report.put("totalRevenue", totalRevenue);
		report.put("expectedCash", expectedCash);
		report.put("cashDifference", cashDifference);
		report.put("generatedAt", LocalDateTime.now());
		return report;
	}
}
