import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { formatApiError } from "../../utils/errorHelper";

export default function OrderManagePage() {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(true);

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

  const handleStatusChange = async (orderId, newStatus) => {
    setError("");
    setSuccess("");
    try {
      const updated = await orderService.updateStatus(orderId, newStatus);
      setSuccess(
        `Đã cập nhật trạng thái phiếu ${updated.orderCode} sang ${newStatus}!`
      );
      if (selectedOrder && selectedOrder.orderId === orderId) {
        setSelectedOrder(updated);
      }
      await loadOrders();
    } catch (err) {
      setError(formatApiError(err, "Không thể cập nhật trạng thái phiếu."));
    }
  };

  const handleDelete = async (orderId) => {
    if (!window.confirm("Bạn chắc chắn muốn xóa phiếu gọi món này?")) return;
    setError("");
    setSuccess("");
    try {
      await orderService.remove(orderId);
      setSuccess("Đã xóa phiếu gọi món!");
      if (selectedOrder && selectedOrder.orderId === orderId) {
        setSelectedOrder(null);
      }
      await loadOrders();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa phiếu gọi món."));
    }
  };

  return (
    <div>
      <h1 className="admin-page-title">🧾 Quản lý Phiếu gọi món (Orders)</h1>
      <p className="admin-page-sub">
        Quản lý dữ liệu phát sinh từ quy trình gọi món trên Order Service
        (:8082). Hoàn thành hoặc hủy đơn tại bàn sẽ tự động giải phóng bàn về
        trạng thái trống.
      </p>

      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}
      {loading && <div className="info-box">Đang tải dữ liệu...</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h2>Danh sách phiếu gọi món ({orders.length})</h2>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã phiếu</th>
                <th>Khách hàng</th>
                <th>Bàn / Hình thức</th>
                <th>Số món</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {orders.length === 0 ? (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center" }}>
                    Chưa có phiếu gọi món nào
                  </td>
                </tr>
              ) : (
                orders.map((order) => (
                  <tr key={order.orderId}>
                    <td>
                      <strong>{order.orderCode}</strong>
                    </td>
                    <td>
                      {order.customerName}
                      {order.customerPhone ? ` (${order.customerPhone})` : ""}
                    </td>
                    <td>
                      {order.tableNumber
                        ? `Bàn ${order.tableNumber}`
                        : "Mang về"}
                    </td>
                    <td>{(order.items || []).length} dòng</td>
                    <td>
                      <strong>{formatPrice(order.totalAmount)}</strong>
                    </td>
                    <td>
                      <select
                        className="status-select"
                        value={order.status}
                        onChange={(e) =>
                          handleStatusChange(order.orderId, e.target.value)
                        }
                      >
                        <option value="PENDING">PENDING</option>
                        <option value="PREPARING">PREPARING</option>
                        <option value="COMPLETED">COMPLETED</option>
                        <option value="CANCELLED">CANCELLED</option>
                      </select>
                    </td>
                    <td className="action-cell">
                      <button
                        type="button"
                        className="btn-sm btn-edit"
                        onClick={() => setSelectedOrder(order)}
                      >
                        Chi tiết
                      </button>
                      <button
                        type="button"
                        className="btn-sm btn-del"
                        onClick={() => handleDelete(order.orderId)}
                      >
                        Xóa
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selectedOrder && (
        <div className="admin-card">
          <div className="admin-card-head">
            <h2>Chi tiết phiếu: {selectedOrder.orderCode}</h2>
            <button
              type="button"
              className="btn-secondary"
              onClick={() => setSelectedOrder(null)}
            >
              Đóng
            </button>
          </div>
          <p style={{ marginBottom: "12px", color: "#475569" }}>
            Khách hàng: <strong>{selectedOrder.customerName}</strong> ·{" "}
            {selectedOrder.tableNumber
              ? `Bàn ${selectedOrder.tableNumber}`
              : "Mang về"}{" "}
            · Trạng thái: <strong>{selectedOrder.status}</strong>
          </p>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Tên món</th>
                  <th>Tùy chọn pha chế</th>
                  <th>Đơn giá</th>
                  <th>SL</th>
                  <th>Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                {(selectedOrder.items || []).map((item, idx) => (
                  <tr key={idx}>
                    <td>
                      <strong>{item.productName}</strong>
                    </td>
                    <td>
                      Size {item.size} · Đường {item.sugarLevel} · Đá{" "}
                      {item.iceLevel}
                      {item.toppingNotes ? ` (${item.toppingNotes})` : ""}
                    </td>
                    <td>{formatPrice(item.unitPrice)}</td>
                    <td>{item.quantity}</td>
                    <td>
                      <strong>{formatPrice(item.subtotal)}</strong>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div
            style={{
              textAlign: "right",
              marginTop: "12px",
              fontSize: "1.1rem",
            }}
          >
            Tổng cộng:{" "}
            <strong className="total-price">
              {formatPrice(selectedOrder.totalAmount)}
            </strong>
          </div>
        </div>
      )}
    </div>
  );
}
