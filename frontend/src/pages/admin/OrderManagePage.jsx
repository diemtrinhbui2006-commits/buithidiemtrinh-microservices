import { useEffect, useState } from "react";
import ThermalReceiptModal from "../../components/ThermalReceiptModal";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { formatApiError } from "../../utils/errorHelper";

export default function OrderManagePage() {
  const [orders, setOrders] = useState([]);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [searchKeyword, setSearchKeyword] = useState("");
  const [receiptOrder, setReceiptOrder] = useState(null);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(true);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const formatDate = (value) =>
    value ? new Date(value).toLocaleString("vi-VN") : "-";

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
      await loadOrders();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa phiếu gọi món."));
    }
  };

  const handleQuickPay = async (order) => {
    setError("");
    setSuccess("");
    try {
      const pay = await paymentService.create({
        orderId: order.orderId,
        paymentMethod: "CASH",
        note: "Thu tiền từ Quản lý phiếu gọi món",
      });
      setSuccess(
        `Đã thu tiền phiếu ${order.orderCode} (${pay.paymentCode}) — đồng bộ hoàn tất qua RabbitMQ!`
      );
      await loadOrders();
    } catch (err) {
      setError(formatApiError(err, "Không thể thanh toán phiếu gọi món."));
    }
  };

  const kw = searchKeyword.trim().toLowerCase();
  const filteredOrders = orders.filter((order) => {
    const matchStatus =
      statusFilter === "ALL" || order.status === statusFilter;
    const matchSearch =
      !kw ||
      (order.orderCode || "").toLowerCase().includes(kw) ||
      (order.customerName || "").toLowerCase().includes(kw);
    return matchStatus && matchSearch;
  });

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}
      {loading && <div className="info-box">Đang tải dữ liệu...</div>}

      <div className="admin-card">
        <div className="admin-card-head" style={{ flexWrap: "wrap", gap: "10px" }}>
          <h2>🧾 Lịch sử Phiếu gọi món ({filteredOrders.length})</h2>

          <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
            <input
              type="text"
              className="admin-search-input"
              placeholder="🔍 Tìm mã phiếu hoặc tên khách..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
            />
            <div className="table-filter-pills">
              {["ALL", "PREPARING", "COMPLETED", "PENDING", "CANCELLED"].map(
                (st) => (
                  <button
                    type="button"
                    key={st}
                    className={`filter-pill ${
                      statusFilter === st ? "active" : ""
                    }`}
                    onClick={() => setStatusFilter(st)}
                  >
                    {st === "ALL" ? "Tất cả" : st}
                  </button>
                )
              )}
            </div>
          </div>
        </div>

        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã phiếu</th>
                <th>Khách hàng</th>
                <th>Bàn / Hình thức</th>
                <th>Thời gian</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredOrders.length === 0 ? (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center" }}>
                    Không có phiếu gọi món nào
                  </td>
                </tr>
              ) : (
                filteredOrders.map((order) => (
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
                    <td>{formatDate(order.createdAt)}</td>
                    <td>
                      <strong style={{ color: "#d97706" }}>
                        {formatPrice(order.totalAmount)}
                      </strong>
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
                      {(order.status === "PENDING" ||
                        order.status === "PREPARING") && (
                        <button
                          type="button"
                          className="btn-sm btn-toggle"
                          onClick={() => handleQuickPay(order)}
                        >
                          💳 Thu tiền
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn-sm btn-edit"
                        onClick={() => setReceiptOrder(order)}
                      >
                        🖨️ Xem &amp; In
                      </button>
                      <button
                        type="button"
                        className="btn-sm btn-del"
                        disabled={order.status === "COMPLETED"}
                        title={
                          order.status === "COMPLETED"
                            ? "Không được xóa đơn đã hoàn tất"
                            : "Xóa phiếu"
                        }
                        onClick={() => handleDelete(order.orderId)}
                      >
                        🗑 Xóa
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      <ThermalReceiptModal
        order={receiptOrder}
        onClose={() => setReceiptOrder(null)}
      />
    </div>
  );
}
