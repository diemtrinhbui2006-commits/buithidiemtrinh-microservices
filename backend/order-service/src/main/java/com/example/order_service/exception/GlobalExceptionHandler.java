package com.example.order_service.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// 1. Bat loi Validation tu cac DTO (@Valid, @NotNull, @NotBlank, @Min...)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}

		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.BAD_REQUEST.value());
		response.put("message", "Dữ liệu yêu cầu không hợp lệ");
		response.put("error", "Dữ liệu yêu cầu không hợp lệ (Validation Error)");
		response.put("errors", errors);
		response.put("details", errors);

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	// 2. Bat loi khong tim thay tai nguyen (404)
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.NOT_FOUND.value());
		response.put("message", ex.getMessage());
		response.put("error", ex.getMessage());

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	// 3. Bat loi nghiep vu logic (400)
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.BAD_REQUEST.value());
		response.put("message", ex.getMessage());
		response.put("error", ex.getMessage());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	// 4. Bat loi ket noi khi giao tiep sang Service khac (503 Service Unavailable)
	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<Map<String, Object>> handleServiceUnavailable(ResourceAccessException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
		response.put("message", "Không thể kết nối đến Service phụ thuộc");
		response.put("error", "Không thể kết nối đến Service phụ thuộc");

		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
	}

	// 5. Bat loi 404 khi API cua Service khac khong tim thay du lieu (404 Not Found)
	@ExceptionHandler(HttpClientErrorException.NotFound.class)
	public ResponseEntity<Map<String, Object>> handleRemoteNotFound(HttpClientErrorException.NotFound ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.NOT_FOUND.value());
		response.put("message", "Không tìm thấy dữ liệu tại Service phụ thuộc");
		response.put("error", "Không tìm thấy dữ liệu tại Service phụ thuộc");

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	// 6. Bat loi khong mong doi tu Service phu thuoc (502 Bad Gateway)
	@ExceptionHandler(RestClientResponseException.class)
	public ResponseEntity<Map<String, Object>> handleRemoteError(RestClientResponseException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.BAD_GATEWAY.value());
		response.put("message", "Service phụ thuộc trả về lỗi không mong đợi: " + ex.getStatusCode());
		response.put("error", "Service phụ thuộc trả về lỗi không mong đợi");

		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
	}

	// 6b. Bat loi rang buoc / trung khoa (400 Bad Request)
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.BAD_REQUEST.value());
		response.put("message", "Dữ liệu bị trùng hoặc đang được tham chiếu, không thể thực hiện!");
		response.put("error", "Dữ liệu bị trùng hoặc đang được tham chiếu");

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	// 7. Bat cac loi he thong khac (500) - ghi log chi tiet, khong lo thong tin noi bo ra Frontend
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
		log.error("Unexpected error in order-service", ex);
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
		response.put("message", "Đã xảy ra lỗi hệ thống, vui lòng thử lại sau");
		response.put("error", "Đã xảy ra lỗi hệ thống, vui lòng thử lại sau");

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
}
