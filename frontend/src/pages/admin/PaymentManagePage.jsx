import { useEffect, useState } from "react";
import { promotionService } from "../../services/operationsService";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { formatApiError } from "../../utils/errorHelper";

const METHODS = [
  { value: "CASH", label: "💵 Tiền mặt" },
  { value: "VNPAY_QR", label: "📱 VNPay / Ngân hàng QR" },
  { value: "MOMO_QR", label: "🟣 Ví điện tử MoMo QR" },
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
  const [promoCode, setPromoCode] = useState("");
  const [appliedPromo, setAppliedPromo] = useState(null);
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
      setSelectedOrderId((prev) => {
        if (prev && unpaid.some((u) => String(u.orderId) === String(prev))) {
          return prev;
        }
        return unpaid.length > 0 ? String(unpaid[0].orderId) : "";
      });
    } catch (err) {
      setError(formatApiError(err, "Không thể tải dữ liệu thanh toán lúc này."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const selectedOrder = pendingOrders.find(
    (o) => String(o.orderId) === String(selectedOrderId)
  );
  const orderSubtotal = Number(selectedOrder?.totalAmount || 0);
  const discountAmount = appliedPromo
    ? Math.min(Number(appliedPromo.discountAmount || 0), orderSubtotal)
    : 0;
  const finalPayable = Math.max(0, orderSubtotal - discountAmount);

  const handleCheckPromo = async () => {
    if (!promoCode.trim() || !selectedOrder) {
      setAppliedPromo(null);
      return;
    }
    try {
      setError("");
      const res = await promotionService.validate(promoCode.trim(), orderSubtotal);
      setAppliedPromo(res);
    } catch (err) {
      setAppliedPromo(null);
      setError(formatApiError(err, "Mã khuyến mãi không hợp lệ."));
    }
  };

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
        promotionCode: appliedPromo ? appliedPromo.code : null,
      });
      setSuccess(
        `Thanh toán thành công ${res.paymentCode} cho đơn ${res.orderCode} (${formatMoney(
          res.amount
        )}) — Đơn hàng đã hoàn tất!`
      );
      setNote("");
      setPromoCode("");
      setAppliedPromo(null);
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
      await paymentService.refund(payment.id, "Hoàn tiền tại quầy quản trị");
      setSuccess(`Đã hoàn tiền giao dịch ${payment.paymentCode} thành công!`);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể hoàn tiền giao dịch."));
    }
  };

  const filteredPayments = payments.filter((p) =>
    statusFilter === "ALL" ? true : p.status === statusFilter
  );

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="stats-grid">
        <div className="stat-card" style={{ borderLeft: "4px solid #16a34a" }}>
          <span>💰 Thực thu (PAID)</span>
          <strong style={{ color: "#15803d", fontSize: "1.35rem" }}>
            {formatMoney(summary.totalPaidAmount)}
          </strong>
          <small className="sub-text">{summary.paidCount} giao dịch thành công</small>
        </div>
        <div className="stat-card" style={{ borderLeft: "4px solid #dc2626" }}>
          <span>↩️ Đã hoàn tiền (REFUNDED)</span>
          <strong style={{ color: "#dc2626", fontSize: "1.35rem" }}>
            {formatMoney(summary.totalRefundedAmount)}
          </strong>
          <small className="sub-text">{summary.refundedCount} giao dịch hoàn</small>
        </div>
        <div className="stat-card" style={{ borderLeft: "4px solid #f59e0b" }}>
          <span>⏳ Đơn chờ thanh toán</span>
          <strong style={{ color: "#d97706", fontSize: "1.35rem" }}>
            {pendingOrders.length}
          </strong>
          <small className="sub-text">Đơn đang pha chế / chờ thu tiền</small>
        </div>
      </div>

      <div className="card">
        <h3 className="card-heading">💳 Thu tiền &amp; Xử lý Thanh toán</h3>
        <form className="admin-form-grid" onSubmit={handlePay} style={{ gap: "14px" }}>
          <div className="form-group">
            <label>Đơn hàng chưa thanh toán *</label>
            <select
              value={selectedOrderId}
              onChange={(e) => {
                setSelectedOrderId(e.target.value);
                setAppliedPromo(null);
              }}
              required
            >
              <option value="">-- Chọn đơn hàng --</option>
              {pendingOrders.map((o) => (
                <option key={o.orderId} value={o.orderId}>
                  {o.orderCode} · {o.customerName} · {formatMoney(o.totalAmount)} ({o.status})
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
            <label>Mã khuyến mãi (nếu có)</label>
            <div style={{ display: "flex", gap: "6px" }}>
              <input
                type="text"
                placeholder="VD: CHINTYN10"
                value={promoCode}
                onChange={(e) => setPromoCode(e.target.value.toUpperCase())}
              />
              <button
                type="button"
                className="btn-secondary btn-sm-pad"
                onClick={handleCheckPromo}
                disabled={!selectedOrder}
              >
                Áp dụng
              </button>
            </div>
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
              className="pos-amber-btn"
              style={{ width: "auto", padding: "10px 20px" }}
              disabled={submitting || pendingOrders.length === 0}
            >
              {submitting ? "Đang xử lý..." : "✅ Xác nhận Thanh toán"}
            </button>
          </div>
        </form>

        {selectedOrder && (
          <div
            style={{
              marginTop: "14px",
              padding: "12px 16px",
              background: "#f8fafc",
              borderRadius: "10px",
              border: "1px solid #e2e8f0",
              display: "flex",
              justifyContent: "space-between",
              alignItems: "center",
              flexWrap: "wrap",
              gap: "12px",
            }}
          >
            <div style={{ fontSize: "0.9rem" }}>
              Đơn <strong>{selectedOrder.orderCode}</strong> ({selectedOrder.customerName}) ·
              Tạm tính: <strong>{formatMoney(orderSubtotal)}</strong>
              {discountAmount > 0 && (
                <>
                  {" "}
                  · Giảm ({appliedPromo?.code}):{" "}
                  <strong style={{ color: "#16a34a" }}>-{formatMoney(discountAmount)}</strong>
                </>
              )}{" "}
              · Thực thu:{" "}
              <strong style={{ color: "#d97706", fontSize: "1.05rem" }}>
                {formatMoney(finalPayable)}
              </strong>
            </div>

            {(paymentMethod === "VNPAY_QR" || paymentMethod === "MOMO_QR") && (
              <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
                <img
                  src={
                    paymentMethod === "VNPAY_QR"
                      ? "/images/payments/techcombank-qr.png"
                      : "/images/payments/wallet-qr.png"
                  }
                  alt="QR Thanh toán"
                  style={{
                    width: "64px",
                    height: "64px",
                    borderRadius: "8px",
                    border: "1px solid #cbd5e1",
                  }}
                />
                <span style={{ fontSize: "0.8rem", color: "#475569" }}>
                  Quét mã {paymentMethod === "VNPAY_QR" ? "Ngân hàng" : "MoMo"}
                </span>
              </div>
            )}
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-header-flex">
          <h3 className="card-heading" style={{ marginBottom: 0 }}>
            🧾 Lịch sử Giao dịch Thanh toán ({filteredPayments.length})
          </h3>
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
                    <td colSpan="8" className="empty-cell">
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
                        {Number(p.discount || 0) > 0 && (
                          <div className="sub-text">
                            Giảm {formatMoney(p.discount)} ({p.promotionCode})
                          </div>
                        )}
                      </td>
                      <td>{p.paymentMethod}</td>
                      <td>
                        <span
                          className={`status-pill ${
                            p.status === "PAID" ? "completed" : "cancelled"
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
                        {p.status === "PAID" ? (
                          <button
                            type="button"
                            className="btn-danger btn-xs"
                            onClick={() => handleRefund(p)}
                          >
                            ↩️ Hoàn tiền
                          </button>
                        ) : (
                          <span style={{ color: "#94a3b8", fontSize: "0.82rem" }}>
                            Đã hoàn
                          </span>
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
