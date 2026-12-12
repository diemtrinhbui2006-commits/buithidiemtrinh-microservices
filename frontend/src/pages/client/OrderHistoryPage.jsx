import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { formatApiError } from "../../utils/errorHelper";

export default function OrderHistoryPage() {
  const [orders, setOrders] = useState([]);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const loadOrders = async () => {
    try {
      setLoading(true);
      const data = await orderService.getAll();
      setOrders(data || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách phiếu gọi món."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const handleCancelOrder = async (order) => {
    if (!window.confirm(`Bạn muốn hủy phiếu gọi món ${order.orderCode}?`)) return;
    setError("");
    setSuccess("");
    try {
      await orderService.updateStatus(order.orderId, "CANCELLED");
      setSuccess(`Đã hủy phiếu ${order.orderCode} thành công!`);
      await loadOrders();
    } catch (err) {
      setError(formatApiError(err, "Không thể hủy phiếu gọi món."));
    }
  };

  const filteredOrders = orders.filter((o) =>
    statusFilter === "ALL" ? true : o.status === statusFilter
  );

  return (
    <div>
      <div className="section-header">
        <h1>🧾 Danh sách Phiếu gọi món gần đây</h1>
        <p>Theo dõi trạng thái pha chế các phiếu gọi món từ Order Service (:8082)</p>
      </div>

      <div className="table-filter-pills" style={{ marginBottom: "16px" }}>
        {["ALL", "PREPARING", "PENDING", "COMPLETED", "CANCELLED"].map((st) => (
          <button
            type="button"
            key={st}
            className={`filter-pill ${statusFilter === st ? "active" : ""}`}
            onClick={() => setStatusFilter(st)}
          >
            {st === "ALL" ? "Tất cả" : st}
          </button>
        ))}
      </div>

      {loading && <div className="info-box">Đang tải danh sách phiếu...</div>}
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      {!loading && !error && filteredOrders.length === 0 && (
        <div className="info-box">Chưa có phiếu gọi món nào phù hợp.</div>
      )}

      <div className="history-grid">
        {filteredOrders.map((order) => (
          <div key={order.orderId} className="history-card">
            <div className="history-card-head">
              <div>
                <strong>{order.orderCode}</strong>
                <div className="cart-item-meta">
                  Khách: {order.customerName} ·{" "}
                  {order.tableNumber ? `Bàn ${order.tableNumber}` : "Mang về"}
                </div>
              </div>
              <span
                className={`status-tag ${
                  order.status === "CANCELLED" ? "tag-off" : "tag-ok"
                }`}
              >
                {order.status}
              </span>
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
              <div>
                <span>Tổng cộng: </span>
                <strong className="total-price">
                  {formatPrice(order.totalAmount)}
                </strong>
              </div>
              {(order.status === "PENDING" || order.status === "PREPARING") && (
                <button
                  type="button"
                  className="btn-sm btn-del"
                  onClick={() => handleCancelOrder(order)}
                >
                  Hủy đơn
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
