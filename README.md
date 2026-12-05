# buithidiemtrinh-microservices — Quản lý Quán Nước / Cafe / Trà Sữa

Đồ án môn học **Lập trình Web 3 – Spring Boot & Microservices (Lab 01 – Lab 04)**
- **Sinh viên:** Bùi Thị Diễm Trinh
- **MSSV:** 2124110287
- **Lớp:** CCQ2411D

---

## 1. Kiến trúc hệ thống & Cơ sở dữ liệu

| Thành phần | Công nghệ / CSDL | Port | Các bảng dữ liệu |
| :--- | :--- | :---: | :--- |
| **Menu Service** (`backend/menu-service`) | Spring Boot 4.2 + MySQL (`menu_db`) | `8081` | `categories`, `menu_items` |
| **Order Service** (`backend/order-service`) | Spring Boot 4.2 + SQL Server (`order_db`) | `8082` | `tables`, `orders`, `order_items` |
| **Message Broker** (RabbitMQ) | RabbitMQ Server + Management UI | `5672` / `15672` | `cafe.order.exchange` → `cafe.menu.stock.queue` (`cafe.order.placed`) |
| **Frontend** (`frontend/`) | ReactJS + Vite + Axios + Router | `5173` | Client (`/` `/menu` `/menu/:id` `/orders`) & Admin (`/admin/*`) |

---

## 2. Giao tiếp Đồng bộ & Bất đồng bộ

1. **Giao tiếp đồng bộ (`RestClient` — Lab 03):**
   - `Order Service` sử dụng `MenuClient` gọi `GET /api/menu-items/{id}` sang `Menu Service` để kiểm tra món còn bán (`isAvailable`), tồn kho (`stockQuantity`) và lấy đơn giá gốc chính xác.
2. **Giao tiếp bất đồng bộ (`RabbitMQ` — Lab 04):**
   - Demo `@Async` và RabbitMQ Queue (`email.queue`, `email.json.queue`) qua `POST /api/demo/order` và `POST /api/demo/order-json`.
   - Nghiệp vụ thực tế: Khi tạo phiếu gọi món (`POST /api/orders`), `Order Service` gửi sự kiện JSON `OrderPlacedEvent` qua `DirectExchange` (`cafe.order.exchange`) với Routing Key `cafe.order.placed`; `Menu Service` lắng nghe `cafe.menu.stock.queue` để trừ `stock_quantity`, tăng `order_count` và tự động tắt `is_available` khi hết phần.

---

## 3. Hướng dẫn khởi chạy hệ thống

1. Khởi động **MySQL** (XAMPP), **SQL Server** (port 1433) và **RabbitMQ Server** (`http://localhost:15672`).
2. Chạy **Menu Service**:
   ```powershell
   cd backend/menu-service
   .\mvnw.cmd spring-boot:run
   ```
3. Chạy **Order Service**:
   ```powershell
   cd backend/order-service
   .\mvnw.cmd spring-boot:run
   ```
4. Chạy **Frontend ReactJS**:
   ```powershell
   cd frontend
   npm.cmd run dev
   ```
   - Giao diện Khách hàng: `http://localhost:5173`
   - Giao diện Quản trị & POS: `http://localhost:5173/admin`
