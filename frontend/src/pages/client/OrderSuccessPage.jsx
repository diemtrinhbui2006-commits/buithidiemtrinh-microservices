import { Link, useLocation } from "react-router-dom";

export default function OrderSuccessPage() {
  const location = useLocation();
  const order = location.state?.order;

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  if (!order) {
    return (
      <div className="success-card">
        <h2>Chưa có thông tin phiếu gọi món</h2>
        <p>Vui lòng quay lại thực đơn để chọn món và tạo phiếu.</p>
        <Link to="/menu" className="btn-primary">
          Quay lại thực đơn
        </Link>
      </div>
    );
  }

  return (
    <div className="success-card">
      <div className="success-icon">✅</div>
      <h1>Đặt món thành công!</h1>
      <p className="success-sub">
        Phiếu gọi món của bạn đã được chuyển xuống quầy pha chế. Vui lòng giữ
        mã phiếu để theo dõi.
      </p>

      <div className="receipt-box">
        <div className="receipt-row">
          <span>Mã phiếu:</span>
          <strong>{order.orderCode}</strong>
        </div>
        <div className="receipt-row">
          <span>Khách hàng:</span>
          <strong>{order.customerName}</strong>
        </div>
        <div className="receipt-row">
          <span>Hình thức / Bàn:</span>
          <strong>
            {order.tableNumber
              ? `Tại quán - Bàn ${order.tableNumber}`
              : "Mang về (TAKE_AWAY)"}
          </strong>
        </div>
        <div className="receipt-row">
          <span>Trạng thái:</span>
          <span className="status-tag tag-ok">{order.status}</span>
        </div>

        <hr />
        <h3>Chi tiết các món đã gọi</h3>
        <ul className="receipt-items">
          {(order.items || []).map((item, idx) => (
            <li key={idx}>
              <div>
                <strong>
                  {item.productName} x {item.quantity}
                </strong>
                <div className="cart-item-meta">
                  Size {item.size} · Đường {item.sugarLevel} · Đá{" "}
                  {item.iceLevel}
                  {item.toppingNotes ? ` · Ghi chú: ${item.toppingNotes}` : ""}
                </div>
              </div>
              <span>{formatPrice(item.subtotal)}</span>
            </li>
          ))}
        </ul>

        <hr />
        <div className="receipt-row total-row">
          <span>TỔNG THANH TOÁN:</span>
          <strong>{formatPrice(order.totalAmount)}</strong>
        </div>
      </div>

      <div className="hero-actions" style={{ justifyContent: "center" }}>
        <Link to="/menu" className="btn-primary">
          + Gọi thêm phiếu mới
        </Link>
        <Link to="/" className="btn-secondary">
          Về trang chủ
        </Link>
      </div>
    </div>
  );
}
