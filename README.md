<<<<<<< HEAD
# buithidiemtrinh-microservices
=======
# buithidiemtrinh-microservices / Coffee & Milk Tea Shop Management
>>>>>>> 4dee3a7aa45e87cdf2efe26b91d5870ae0538682

Đồ án Spring Boot Microservices: **Quản lý quán nước / Cafe / Trà sữa**
- **Sinh viên:** Bùi Thị Diễm Trinh
- **MSSV:** 2124110287
- **Lớp:** CCQ2411D

---

## 1. Cấu trúc Microservices & Các bảng dữ liệu:

### 🍵 Menu Service (`backend/menu-service` - Port 8081)
- **Hệ quản trị CSDL:** **MySQL** (`menu_db`)
- **Các bảng dữ liệu:**
  1. `categories`: Danh mục thực đơn (Cà phê, Trà sữa, Trà trái cây, Topping)
  2. `menu_items`: Món nước trên thực đơn (tên món, mô tả, đơn giá, tình trạng mở bán, ảnh, danh mục)

### 🧾 Order Service (`backend/order-service` - Port 8082)
- **Hệ quản trị CSDL:** **SQL Server** (`order_db`)
- **Các bảng dữ liệu:**
  1. `tables`: Danh sách bàn trong quán (số bàn, số chỗ ngồi, trạng thái bàn EMPTY/OCCUPIED)
  2. `orders`: Đơn gọi món / Hóa đơn (mã đơn, bàn, tên khách, tổng tiền, trạng thái)
  3. `order_items`: Chi tiết món trong phiếu gọi món (mã món, tên món, đơn giá, số lượng, size, % đường, % đá, topping, thành tiền)

---

## 2. Quy trình nghiệp vụ chính:
> **Khách hàng gọi món. Kiểm tra thông tin món, lấy đơn giá, tính tổng tiền và tạo phiếu gọi món.**
- Client gửi yêu cầu gọi món tới Order Service (`POST /api/orders/order-slip`).
- Order Service kiểm tra bàn và trạng thái bàn.
- Order Service gọi sang Menu Service (Port 8081) để xác thực từng món nước, kiểm tra tình trạng còn bán và lấy đúng đơn giá gốc.
- Order Service tính thành tiền từng món và tổng tiền phiếu gọi món.
- Order Service lưu vào SQL Server và trả về Phiếu gọi món hoàn chỉnh (`OrderResponseDTO`).
