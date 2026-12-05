import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { formatApiError } from "../../utils/errorHelper";

export default function OrderHistoryPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  useEffect(() => {
    async function loadOrders() {
      try {
        setLoading(true);
        const data = await orderService.getAll();
        setOrders(data || []);
      } catch (err) {
        setError(formatApiError(err, "Không thể tải danh sách phiếu gọi món."));
      } finally {
        setLoading(false);
      }
    }
    loadOrders();
  }, []);

  return (
    <div>
      <div className="section-header">
        <h1>🧾 Danh sách Phiếu gọi món gần đây</h1>
        <p>Theo dõi trạng thái pha chế các phiếu gọi món từ Order Service (:8082)</p>
      </div>

      {loading && <div className="info-box">Đang tải danh sách phiếu...</div>}
      {error && <div className="error-box">⚠️ {error}</div>}

      {!loading && !error && orders.length === 0 && (
        <div className="info-box">Chưa có phiếu gọi món nào.</div>
      )}

      <div className="history-grid">
        {orders.map((order) => (
          <div key={order.orderId} className="history-card">
            <div className="history-card-head">
              <div>
                <strong>{order.orderCode}</strong>
                <div className="cart-item-meta">
                  Khách: {order.customerName} ·{" "}
                  {order.tableNumber ? `Bàn ${order.tableNumber}` : "Mang về"}
                </div>
              </div>
              <span className="status-tag tag-ok">{order.status}</span>
            </div>

            <ul className="receipt-items">
              {(order.items || []).map((item, idx) => (
                <li key={idx}>
                  <span>
                    {item.productName} x {item.quantity} ({item.size})
                  </span>
                  <span>{formatPrice(item.subtotal)}</span>
                </li>
              ))}
            </ul>

            <div className="history-card-foot">
              <span>Tổng cộng:</span>
              <strong className="total-price">
                {formatPrice(order.totalAmount)}
              </strong>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
