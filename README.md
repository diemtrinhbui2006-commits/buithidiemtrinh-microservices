# buithidiemtrinh-microservices — Quản lý Quán Nước / Cafe / Trà Sữa

Đồ án môn học **Lập trình Web 3 – Spring Boot & Microservices (Lab 01 – Lab 05)**

- **Sinh viên:** Bùi Thị Diễm Trinh
- **MSSV:** 2124110287
- **Lớp:** CCQ2411D
- **Đề tài:** Hệ thống Quản lý Quán Nước / Quán Cà Phê / Trà Sữa

---

## 1. Danh sách Microservices, Port & Database

| Thành phần | Port | Database / Công nghệ | Các bảng / Vai trò chính |
| :--- | :---: | :--- | :--- |
| **Menu Service** (`backend/menu-service`) | `8081` | MySQL (`menu_db`) | `categories`, `menu_items`, `processed_order_events` — Quản lý danh mục, món nước, giá bán, tồn kho món & lượt gọi |
| **Order Service** (`backend/order-service`) | `8082` | SQL Server (`order_db`) | `tables`, `orders`, `order_items` — Quản lý bàn phục vụ, phiếu gọi món, tiếp nhận thông báo hệ thống |
| **Inventory Service** (`backend/inventory-service`) | `8083` | MySQL (`inventory_db`) | `ingredients`, `inventory_transactions` — Quản lý kho nguyên liệu, nhập/xuất kho, cảnh báo sắp hết |
| **Payment Service** (`backend/payment-service`) | `8084` | SQL Server (`payment_db`) | `payments` — Xử lý thanh toán (`CASH`, `VNPAY_QR`, `MOMO_QR`, `CARD`), hoàn tiền (`REFUNDED`), thống kê doanh thu |
| **Message Broker** | `5672` / `15672` | RabbitMQ Server | `cafe.order.exchange`, `cafe.payment.exchange`, `cafe.alert.exchange` |
| **Frontend Web** (`frontend/`) | `5173` | ReactJS + Vite + Axios | Giao diện Client (`/*`, `/menu`, `/orders`, `/login`) & Admin POS (`/admin/*`) |

---

## 2. Công nghệ sử dụng

- **Backend:** Java 21, Spring Boot 4.2.0, Spring Web (`RestClient`), Spring Data JPA, Jakarta Validation, Spring AMQP (`RabbitMQ`), `@Scheduled`, SLF4J File Logging, Spring Dotenv / `spring.config.import`.
- **Database:** MySQL (`menu_db`, `inventory_db`) & Microsoft SQL Server (`order_db`, `payment_db`).
- **Message Broker:** RabbitMQ Server (`DirectExchange`, `Queue`, `Binding`, `Routing Key`, `JacksonJsonMessageConverter`).
- **Frontend:** ReactJS 19, Vite, Axios, React Router DOM, Mock Authentication (`src/services/authService.js`).

---

## 3. Chức năng & Quy trình nghiệp vụ đã hoàn thành

1. **CRUD, Tìm kiếm, Lọc & Phân trang đầy đủ** trên cả 4 Microservices (`categories`, `menu_items`, `tables`, `orders`, `ingredients`, `payments`), xử lý lỗi tập trung (`GlobalExceptionHandler`) và ghi log ra `logs/*.log`.
2. **Quy trình 1 — Đặt món & Cập nhật tồn kho (RestClient + RabbitMQ):**
   - `Order Service` gọi đồng bộ `RestClient` sang `Menu Service` kiểm tra món, trạng thái mở bán, tồn kho và lấy đơn giá gốc.
   - Sau khi lưu đơn hàng, `Order Service` gửi `OrderPlacedEvent` qua `cafe.order.exchange` (`cafe.order.placed`) tới 2 queue: `cafe.menu.stock.queue` (`Menu Service` trừ tồn kho & tăng lượt gọi) và `cafe.inventory.deduct.queue` (`Inventory Service` trừ ly tiêu hao `ING-CUP`), có kiểm tra **Idempotency** chống xử lý trùng lặp.
3. **Quy trình 2 — Thanh toán & Hoàn tất đơn hàng (RestClient + RabbitMQ):**
   - `Payment Service` gọi đồng bộ `RestClient` sang `Order Service` kiểm tra đơn & tổng tiền, lưu giao dịch vào `payment_db`, rồi gửi `PaymentCompletedEvent` qua `cafe.payment.exchange` (`cafe.payment.completed`) tới `cafe.order.payment.queue` để `Order Service` cập nhật trạng thái `COMPLETED` và giải phóng bàn `EMPTY`.
4. **Tác vụ định kỳ `@Scheduled` + RabbitMQ:**
   - Tự động kiểm tra món sắp hết, nguyên liệu dưới ngưỡng và đơn đang chờ xử lý, gửi thông báo qua `cafe.alert.exchange` → `cafe.system.alert.queue` để hiển thị trên Admin Dashboard.
5. **Giao diện Web ReactJS (Client & Admin POS):**
   - Client: Xem thực đơn, tùy chọn Size/Đường/Đá/Topping, đặt món, theo dõi & hủy đơn, đăng nhập giả lập (`/login`).
   - Admin: Dashboard thống kê & thông báo RabbitMQ, POS bán hàng tại quầy tích hợp thanh toán & in hóa đơn nhiệt, CRUD Danh mục/Món/Bàn/Kho nguyên liệu/Thanh toán.

---

## 4. Hướng dẫn khởi chạy hệ thống

1. Khởi động **MySQL** (`3306`), **SQL Server** (`1433`, đảm bảo đã chạy script trong `database/`) và **RabbitMQ Server** (`15672`).
2. Chạy lần lượt **4 Microservices** trên 4 terminal:
   ```powershell
   cd backend/menu-service && .\mvnw.cmd spring-boot:run
   cd backend/order-service && .\mvnw.cmd spring-boot:run
   cd backend/inventory-service && .\mvnw.cmd spring-boot:run
   cd backend/payment-service && .\mvnw.cmd spring-boot:run
   ```
3. Chạy **Frontend ReactJS**:
   ```powershell
   cd frontend
   npm.cmd run dev
   ```
   - Giao diện Khách hàng: `http://localhost:5173`
   - Giao diện Quản trị & POS: `http://localhost:5173/admin`

---

## 5. Tài liệu đồ án & Kiểm thử

- Tài liệu phân tích & thiết kế hệ thống (V2): [docs/BuiThiDiemTrinh_MS_V2.docx](docs/BuiThiDiemTrinh_MS_V2.docx)
- Tập tin Excel tự kiểm thử: [docs/BuiThiDiemTrinh_2124110287.xlsx](docs/BuiThiDiemTrinh_2124110287.xlsx)
- Script SQL khởi tạo Database: [database/](database/)
- Postman Collection:
  - [Lab04_RabbitMQ_Postman_Collection.json](Lab04_RabbitMQ_Postman_Collection.json)
  - [Lab05_Inventory_Payment_Postman_Collection.json](Lab05_Inventory_Payment_Postman_Collection.json)
