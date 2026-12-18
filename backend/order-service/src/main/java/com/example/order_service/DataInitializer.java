package com.example.order_service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.order_service.entity.DiningTable;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.entity.QrTableToken;
import com.example.order_service.entity.TableReservation;
import com.example.order_service.entity.WorkShift;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.QrTableTokenRepository;
import com.example.order_service.repository.TableRepository;
import com.example.order_service.repository.TableReservationRepository;
import com.example.order_service.repository.WorkShiftRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initOrderDatabase(
		OrderRepository orderRepository,
		TableRepository tableRepository,
		TableReservationRepository reservationRepository,
		WorkShiftRepository shiftRepository,
		QrTableTokenRepository qrTableTokenRepository,
		JdbcTemplate jdbcTemplate
	) {
		return args -> {
			try {
				// Chuyen cac cot chua tieng Viet sang NVARCHAR tren SQL Server de tranh loi font dau '?'
				jdbcTemplate.execute("ALTER TABLE tables ALTER COLUMN name NVARCHAR(50) NULL");
				jdbcTemplate.execute("ALTER TABLE tables ALTER COLUMN location NVARCHAR(100) NULL");
				jdbcTemplate.execute("ALTER TABLE orders ALTER COLUMN customer_name NVARCHAR(100) NULL");
				jdbcTemplate.execute("ALTER TABLE order_items ALTER COLUMN product_name NVARCHAR(150) NOT NULL");
				jdbcTemplate.execute("ALTER TABLE order_items ALTER COLUMN topping_notes NVARCHAR(255) NULL");

				// Sua lai du lieu mau bi loi '?' neu co trong DB cu
				jdbcTemplate.execute("UPDATE tables SET location = N'Tầng 1' WHERE location LIKE N'%?%' AND table_number IN (1, 2, 5)");
				jdbcTemplate.execute("UPDATE tables SET location = N'Sân vườn' WHERE location LIKE N'%?%' AND table_number = 3");
				jdbcTemplate.execute("UPDATE tables SET location = N'Phòng lạnh' WHERE location LIKE N'%?%' AND table_number = 4");
				jdbcTemplate.execute("UPDATE orders SET customer_name = N'Nguyễn Văn An' WHERE order_code = 'ORD-1001' AND customer_name LIKE N'%?%'");
				jdbcTemplate.execute("UPDATE order_items SET product_name = N'Trà sữa Oolong nướng', topping_notes = N'Thêm trân châu đen' WHERE product_id = 2 AND (product_name LIKE N'%?%' OR topping_notes LIKE N'%?%')");
				jdbcTemplate.execute("UPDATE order_items SET product_name = N'Cà phê muối', topping_notes = N'Ít đá' WHERE product_id = 1 AND (product_name LIKE N'%?%' OR topping_notes LIKE N'%?%')");
			} catch (Exception e) {
				System.err.println("NVARCHAR column check skipped: " + e.getMessage());
			}

			try {
				// 1. Tao danh sach ban (tables)
				if (tableRepository.count() == 0) {
					tableRepository.save(new DiningTable(null, 1, "Bàn 1", 4, "EMPTY", "Tầng 1"));
					tableRepository.save(new DiningTable(null, 2, "Bàn 2", 2, "OCCUPIED", "Tầng 1"));
					tableRepository.save(new DiningTable(null, 3, "Bàn 3", 6, "EMPTY", "Sân vườn"));
					tableRepository.save(new DiningTable(null, 4, "Bàn 4", 4, "RESERVED", "Phòng lạnh"));
					tableRepository.save(new DiningTable(null, 5, "Bàn 5", 4, "OCCUPIED", "Tầng 1"));
				}

				// 2. Tao don hang mau (orders & order_items)
				if (orderRepository.count() == 0) {
					Order sampleOrder = new Order(
						null,
						"ORD-1001",
						"Nguyễn Văn An",
						"0901234567",
						5,
						"DINE_IN",
						BigDecimal.ZERO,
						"PREPARING"
					);

					OrderItem item1 = new OrderItem(
						null,
						2L,
						"Trà sữa Oolong nướng",
						new BigDecimal("45000"),
						2,
						"L",
						"50%",
						"70%",
						"Thêm trân châu đen",
						new BigDecimal("90000")
					);

					OrderItem item2 = new OrderItem(
						null,
						1L,
						"Cà phê muối",
						new BigDecimal("35000"),
						1,
						"M",
						"100%",
						"100%",
						"Ít đá",
						new BigDecimal("35000")
					);

					sampleOrder.addItem(item1);
					sampleOrder.addItem(item2);
					sampleOrder.setTotalAmount(new BigDecimal("125000"));

					orderRepository.save(sampleOrder);
				}

				// 3. Bo sung lich dat ban mau (table_reservations)
				if (reservationRepository.count() == 0) {
					reservationRepository.save(new TableReservation(
						null,
						4,
						"Bàn 4",
						"Lê Minh Anh",
						"0912345678",
						4,
						LocalDateTime.now().plusHours(2),
						"BOOKED",
						"Đặt bàn phòng lạnh họp nhóm"
					));
				}

				// 4. Bo sung ca lam viec mau (work_shifts)
				if (shiftRepository.count() == 0) {
					shiftRepository.save(new WorkShift(
						null,
						"admin",
						"Quản trị viên ChinTyn",
						LocalDateTime.now().minusHours(2),
						null,
						new BigDecimal("1000000"),
						new BigDecimal("1000000"),
						null,
						"OPEN",
						"Ca sáng mặc định"
					));
				}

				// 5. Bo sung ma QR cho tung ban (qr_table_tokens)
				if (qrTableTokenRepository.count() == 0) {
					for (DiningTable t : tableRepository.findAll()) {
						qrTableTokenRepository.save(
							new QrTableToken(null, t.getTableNumber(), "CHINTYN-BAN-" + t.getTableNumber(), true)
						);
					}
				}
			} catch (Exception e) {
				System.err.println("Order data initialization skipped: " + e.getMessage());
			}
		};
	}
}
