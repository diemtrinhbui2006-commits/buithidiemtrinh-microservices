import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { formatApiError } from "../../utils/errorHelper";

const METHODS = [
  { value: "CASH", label: "💵 Tiền mặt" },
  { value: "VNPAY_QR", label: "📱 VNPay QR" },
  { value: "MOMO_QR", label: "🟣 MoMo QR" },
  { value: "CARD", label: "💳 Thẻ ngân hàng" },
];

export default function PaymentManagePage() {
  const [payments, setPayments] = useState([]);
  const [pendingOrders, setPendingOrders] = useState([]);
  const [summary, setSummary] = useState({
    totalTransactions: 0,
    paidCount: 0,
    refundedCount: 0,
    totalPaidAmount: 0,
    totalRefundedAmount: 0,
  });

  const [selectedOrderId, setSelectedOrderId] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("VNPAY_QR");
  const [note, setNote] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatMoney = (v) => Number(v || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setLoading(true);
      const [payList, sumData, allOrders] = await Promise.all([
        paymentService.getAll(),
        paymentService.getSummary(),
        orderService.getAll(),
      ]);

      setPayments(payList || []);
      setSummary(
        sumData || {
          totalTransactions: 0,
          paidCount: 0,
          refundedCount: 0,
          totalPaidAmount: 0,
          totalRefundedAmount: 0,
        }
      );

      const unpaid = (allOrders || []).filter(
        (o) =>
          (o.status === "PREPARING" || o.status === "PENDING") &&
          !(payList || []).some((p) => p.orderId === o.orderId && p.status === "PAID")
      );
      setPendingOrders(unpaid);
      if (unpaid.length > 0 && !selectedOrderId) {
        setSelectedOrderId(String(unpaid[0].orderId));
      }
    } catch (err) {
      setError(
        formatApiError(err, "Không thể kết nối Payment Service (Port 8084).")
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handlePay = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    if (!selectedOrderId) {
      setError("Vui lòng chọn đơn hàng cần thanh toán!");
      return;
    }

    try {
      setSubmitting(true);
      const res = await paymentService.create({
        orderId: Number(selectedOrderId),
        paymentMethod,
        note: note.trim() || `Thanh toán bằng ${paymentMethod}`,
      });
      setSuccess(
        `Thanh toán thành công ${res.paymentCode} cho đơn ${res.orderCode} (${formatMoney(
          res.amount
        )}) — RabbitMQ đã đồng bộ trạng thái COMPLETED!`
      );
      setNote("");
      setSelectedOrderId("");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể thực hiện thanh toán."));
    } finally {
      setSubmitting(false);
    }
  };

  const handleRefund = async (payment) => {
    if (
      !window.confirm(
        `Xác nhận hoàn tiền giao dịch ${payment.paymentCode} (${formatMoney(
          payment.amount
        )})?`
      )
    ) {
      return;
    }
    setError("");
    setSuccess("");
    try {
      await paymentService.refund(payment.id, "Hoàn tiền từ trang Quản trị");
      setSuccess(
        `Đã hoàn tiền giao dịch ${payment.paymentCode} và đồng bộ qua RabbitMQ!`
      );
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể hoàn tiền giao dịch."));
    }
  };

  const filteredPayments = payments.filter((p) =>
    statusFilter === "ALL" ? true : p.status === statusFilter
  );

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      <div className="stats-grid" style={{ marginBottom: "18px" }}>
        <div className="stat-card">
          <div className="stat-label">💰 Thực thu (PAID)</div>
          <div className="stat-value stat-money">
            {formatMoney(summary.totalPaidAmount)}
          </div>
          <small>{summary.paidCount} giao dịch thành công</small>
        </div>
        <div className="stat-card">
          <div className="stat-label">↩️ Đã hoàn tiền (REFUNDED)</div>
          <div className="stat-value" style={{ color: "#dc2626" }}>
            {formatMoney(summary.totalRefundedAmount)}
          </div>
          <small>{summary.refundedCount} giao dịch hoàn</small>
        </div>
        <div className="stat-card">
          <div className="stat-label">⏳ Đơn chờ thanh toán</div>
          <div className="stat-value">{pendingOrders.length}</div>
          <small>Sẵn sàng thu tiền qua Payment Service</small>
        </div>
      </div>

      <div className="admin-card">
        <h2>💳 Xử lý Thanh toán (RestClient → Order Service + RabbitMQ)</h2>
        <form className="admin-form-grid" onSubmit={handlePay}>
          <div className="form-group">
            <label>Chọn đơn hàng chưa thanh toán *</label>
            <select
              value={selectedOrderId}
              onChange={(e) => setSelectedOrderId(e.target.value)}
              required
            >
              <option value="">-- Chọn đơn hàng --</option>
              {pendingOrders.map((o) => (
                <option key={o.orderId} value={o.orderId}>
                  {o.orderCode} · {o.customerName} · {formatMoney(o.totalAmount)} (
                  {o.status})
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label>Phương thức thanh toán *</label>
            <select
              value={paymentMethod}
              onChange={(e) => setPaymentMethod(e.target.value)}
            >
              {METHODS.map((m) => (
                <option key={m.value} value={m.value}>
                  {m.label}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label>Ghi chú giao dịch</label>
            <input
              type="text"
              placeholder="VD: Khách chuyển khoản QR..."
              value={note}
              onChange={(e) => setNote(e.target.value)}
            />
          </div>

          <div className="admin-form-actions">
            <button
              type="submit"
              className="btn-primary"
              disabled={submitting || pendingOrders.length === 0}
            >
              {submitting ? "Đang xử lý..." : "Xác nhận Thanh toán"}
            </button>
          </div>
        </form>
      </div>

      <div className="admin-card">
        <div className="admin-card-head" style={{ flexWrap: "wrap", gap: "10px" }}>
          <h2>🧾 Lịch sử Giao dịch Thanh toán ({filteredPayments.length})</h2>
          <div className="table-filter-pills">
            {["ALL", "PAID", "REFUNDED"].map((st) => (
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
        </div>

        {loading ? (
          <div className="info-box">Đang tải lịch sử thanh toán...</div>
        ) : (
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Mã GD</th>
                  <th>Mã đơn</th>
                  <th>Số tiền</th>
                  <th>Phương thức</th>
                  <th>Trạng thái</th>
                  <th>Thời gian</th>
                  <th>Ghi chú</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {filteredPayments.length === 0 ? (
                  <tr>
                    <td colSpan="8" style={{ textAlign: "center" }}>
                      Chưa có giao dịch thanh toán nào
                    </td>
                  </tr>
                ) : (
                  filteredPayments.map((p) => (
                    <tr key={p.id}>
                      <td>
                        <strong>{p.paymentCode}</strong>
                      </td>
                      <td>{p.orderCode}</td>
                      <td>
                        <strong>{formatMoney(p.amount)}</strong>
                      </td>
                      <td>{p.paymentMethod}</td>
                      <td>
                        <span
                          className={`status-tag ${
                            p.status === "PAID" ? "tag-ok" : "tag-off"
                          }`}
                        >
                          {p.status}
                        </span>
                      </td>
                      <td>
                        {p.paidAt
                          ? new Date(p.paidAt).toLocaleString("vi-VN")
                          : "-"}
                      </td>
                      <td>{p.note || "-"}</td>
                      <td>
                        {p.status === "PAID" && (
                          <button
                            type="button"
                            className="btn-sm btn-del"
                            onClick={() => handleRefund(p)}
                          >
                            Hoàn tiền
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
