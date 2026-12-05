import { Link } from "react-router-dom";

export default function HomePage() {
  return (
    <section className="home-page">
      <div className="hero-banner">
        <span className="hero-badge">Lab 03 · Microservices &amp; ReactJS</span>
        <h1>Quản lý Quán Nước · Cafe · Trà Sữa</h1>
        <p>
          Khách hàng xem thực đơn, chọn topping/size/đường/đá và tạo phiếu gọi
          món trực tiếp qua kiến trúc Microservices.
        </p>
        <div className="hero-actions">
          <Link to="/menu" className="btn-hero-primary">
            ☕ Xem thực đơn &amp; Gọi món ngay
          </Link>
          <Link to="/admin" className="btn-hero-secondary">
            📊 Khu vực Quản trị
          </Link>
        </div>
      </div>

      <div className="arch-grid">
        <div className="arch-card">
          <h3>ReactJS Frontend (Port 5173)</h3>
          <p>
            Giao tiếp RESTful API thông qua Axios (`menuApi` &amp; `orderApi`),
            cấu hình biến môi trường `.env` và React Router DOM.
          </p>
        </div>
        <div className="arch-card">
          <h3>Menu Service (Port 8081 · MySQL)</h3>
          <p>
            Quản lý danh mục đồ uống (`categories`) và thực đơn món nước
            (`menu_items`) kèm CORS tập trung (`CorsConfig`).
          </p>
        </div>
        <div className="arch-card">
          <h3>Order Service (Port 8082 · SQL Server)</h3>
          <p>
            Tiếp nhận phiếu gọi món (`tables`, `orders`, `order_items`), gọi
            sang Menu Service bằng `RestClient` để kiểm tra món và đơn giá.
          </p>
        </div>
      </div>
    </section>
  );
}
