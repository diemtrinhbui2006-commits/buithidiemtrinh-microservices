import { Link } from "react-router-dom";

export default function HomePage() {
  return (
    <section className="home-page">
      <div className="hero-banner">
        <span className="hero-badge">Lab 05 · 4 Microservices &amp; RabbitMQ</span>
        <h1>Quản lý Quán Nước · Cafe · Trà Sữa</h1>
        <p>
          Khách hàng xem thực đơn, chọn topping/size/đường/đá và tạo phiếu gọi
          món qua kiến trúc 4 Microservices (Menu, Order, Inventory, Payment) kết
          hợp RestClient và RabbitMQ.
        </p>
        <div className="hero-actions">
          <Link to="/menu" className="btn-hero-primary">
            ☕ Xem thực đơn &amp; Gọi món ngay
          </Link>
          <Link to="/admin" className="btn-hero-secondary">
            📊 Khu vực Quản trị
          </Link>
          <Link to="/login" className="btn-hero-secondary">
            🔐 Đăng nhập giả lập
          </Link>
        </div>
      </div>

      <div className="arch-grid">
        <div className="arch-card">
          <h3>Menu Service (Port 8081 · MySQL)</h3>
          <p>
            Quản lý danh mục (`categories`), thực đơn (`menu_items`), tồn kho
            món và cập nhật lượt gọi bất đồng bộ qua RabbitMQ.
          </p>
        </div>
        <div className="arch-card">
          <h3>Order Service (Port 8082 · SQL Server)</h3>
          <p>
            Quản lý bàn (`tables`), phiếu gọi món (`orders`), kiểm tra món qua
            `RestClient` và phát/nhận sự kiện `RabbitMQ`.
          </p>
        </div>
        <div className="arch-card">
          <h3>Inventory Service (Port 8083 · MySQL)</h3>
          <p>
            Quản lý nguyên liệu (`ingredients`), nhập/xuất kho, cảnh báo định kỳ
            `@Scheduled` và trừ ly tự động theo đơn hàng.
          </p>
        </div>
        <div className="arch-card">
          <h3>Payment Service (Port 8084 · SQL Server)</h3>
          <p>
            Xử lý thanh toán &amp; hoàn tiền (`payments`), xác thực đơn qua
            `RestClient` và đồng bộ trạng thái đơn qua RabbitMQ.
          </p>
        </div>
      </div>
    </section>
  );
}
