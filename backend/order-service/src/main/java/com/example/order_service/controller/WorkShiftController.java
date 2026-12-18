package com.example.order_service.controller;

import java.util.List;
import java.util.Map;

import com.example.order_service.dto.ShiftDto;
import com.example.order_service.entity.WorkShift;
import com.example.order_service.service.WorkShiftService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shifts")
public class WorkShiftController {

	private final WorkShiftService workShiftService;

	public WorkShiftController(WorkShiftService workShiftService) {
		this.workShiftService = workShiftService;
	}

	@GetMapping
	public List<WorkShift> getAllShifts() {
		return workShiftService.getAllShifts();
	}

	@GetMapping("/current")
	public Map<String, Object> getCurrentShift() {
		return workShiftService.getCurrentShiftState();
	}

	@PostMapping("/open")
	public ResponseEntity<WorkShift> openShift(@Valid @RequestBody ShiftDto.OpenShiftRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(workShiftService.openShift(request));
	}

	@PostMapping("/{id}/close")
	public WorkShift closeShift(
		@PathVariable Long id,
		@Valid @RequestBody ShiftDto.CloseShiftRequest request
	) {
		return workShiftService.closeShift(id, request);
	}

	@GetMapping("/{id}/daily-report")
	public Map<String, Object> getDailyReport(@PathVariable Long id) {
		return workShiftService.getDailyReport(id);
	}
}
