package com.example.product_service.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	// Xử lý lỗi không tìm thấy dữ liệu (404)
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
		return ResponseEntity
			.status(HttpStatus.NOT_FOUND)
			.body(Map.of("message", ex.getMessage()));
	}

	// Xử lý lỗi Validation (400)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(error ->
			errors.put(error.getField(), error.getDefaultMessage())
		);
		return ResponseEntity
			.badRequest()
			.body(Map.of(
				"message", "Dữ liệu không hợp lệ",
				"errors", errors
			));
	}

	// Xử lý lỗi ràng buộc dữ liệu (400)
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<?> handleDataIntegrity(DataIntegrityViolationException ex) {
		return ResponseEntity
			.badRequest()
			.body(Map.of("message", "Dữ liệu đang được sử dụng hoặc vi phạm ràng buộc, không thể thực hiện!"));
	}
}
