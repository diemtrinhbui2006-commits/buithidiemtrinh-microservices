package com.example.order_service.controller;

import com.example.order_service.dto.EmailMessageDTO;
import com.example.order_service.messaging.EmailProducer;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

	private final EmailProducer emailProducer;

	public AsyncDemoController(EmailProducer emailProducer) {
		this.emailProducer = emailProducer;
	}

	@PostMapping("/order")
	public String createOrder() throws InterruptedException {
		System.out.println("Bắt đầu đặt hàng");
		System.out.println("Request Thread: " + Thread.currentThread().getName());
		Thread.sleep(1000); // Mô phỏng xử lý đơn hàng
		System.out.println("Lưu đơn hàng thành công");
		// emailService.sendEmail(); // comment không được xóa
		emailProducer.sendMessage("Gửi Email xác nhận đơn hàng");
		System.out.println("Trả Response cho Client");
		return "Đặt hàng thành công";
	}

	@PostMapping("/order-json")
	public String createOrderJson(@Valid @RequestBody EmailMessageDTO request) throws InterruptedException {
		System.out.println("Bắt đầu đặt hàng (JSON)");
		System.out.println("Request Thread: " + Thread.currentThread().getName());
		Thread.sleep(1000);
		System.out.println("Lưu đơn hàng thành công");
		emailProducer.sendJsonMessage(request);
		System.out.println("Trả Response cho Client");
		return "Đã gửi Message JSON xác nhận đơn hàng: " + request.orderCode();
	}
}
