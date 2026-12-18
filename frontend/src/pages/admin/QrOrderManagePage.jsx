import { useEffect, useState } from "react";
import { qrOrderService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";
import { generateQrDataUrl } from "../../utils/qrCodeSvg";

export default function QrOrderManagePage() {
  const [tokens, setTokens] = useState([]);
  const [guestOrders, setGuestOrders] = useState([]);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setError("");
      const [tList, oList] = await Promise.all([
        qrOrderService.getTokens(),
        qrOrderService.getOrders(),
      ]);
      setTokens(tList || []);
      setGuestOrders(oList || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải dữ liệu QR gọi món."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const buildGuestUrl = (token) =>
    `${window.location.origin}/guest-order?token=${encodeURIComponent(token)}`;

  const handleRegenerate = async (tableNumber) => {
    try {
      setError("");
      await qrOrderService.regenerateToken(tableNumber);
      setSuccess(`Đã làm mới mã QR cho Bàn ${tableNumber}!`);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo lại mã QR."));
    }
  };

  const handleApprove = async (id) => {
    try {
      setError("");
      const res = await qrOrderService.approveOrder(id);
      setSuccess(
        `Đã duyệt đơn QR #${id} → Phiếu pha chế ${res.createdOrder?.orderCode || ""}!`
      );
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể duyệt đơn QR."));
    }
  };

  const handleReject = async (id) => {
    try {
      setError("");
      await qrOrderService.rejectOrder(id);
      setSuccess(`Đã từ chối đơn QR #${id}.`);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể từ chối đơn QR."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <section className="card" style={{ marginBottom: "18px" }}>
        <div className="card-header-flex">
          <h3 className="card-heading">🔔 Đơn QR khách gửi từ bàn ({guestOrders.length})</h3>
          <button type="button" className="btn-secondary btn-sm-pad" onClick={loadData}>
            🔄 Tải lại
          </button>
        </div>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Bàn / Khách</th>
                <th>Món khách chọn</th>
                <th>Tổng tạm tính</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {guestOrders.length === 0 ? (
                <tr>
                  <td colSpan="5" className="empty-cell">
                    Chưa có đơn gọi món từ QR bàn. Hãy mở thử link QR ở bên dưới để kiểm tra!
                  </td>
                </tr>
              ) : (
                guestOrders.map((go) => (
                  <tr key={go.id}>
                    <td>
                      <strong>Bàn {go.tableNumber}</strong>
                      <div className="sub-text">{go.customerName || "Khách"}</div>
                      {go.note && <div className="sub-text">📝 {go.note}</div>}
                    </td>
                    <td>
                      {(go.items || []).map((it) => (
                        <div key={it.id} style={{ fontSize: "0.84rem" }}>
                          • {it.productName} ({it.size}) x{it.quantity}
                        </div>
                      ))}
                    </td>
                    <td>
                      <strong>{formatPrice(go.estimatedTotal)}</strong>
                    </td>
                    <td>
                      <span
                        className={`status-pill ${
                          go.status === "APPROVED"
                            ? "completed"
                            : go.status === "REJECTED"
                            ? "cancelled"
                            : "pending"
                        }`}
                      >
                        {go.status}
                      </span>
                      {go.approvedOrderCode && (
                        <div className="sub-text">→ {go.approvedOrderCode}</div>
                      )}
                    </td>
                    <td>
                      {go.status === "QUEUED" && (
                        <div className="action-btn-group">
                          <button
                            type="button"
                            className="btn-primary btn-xs"
                            onClick={() => handleApprove(go.id)}
                          >
                            ✅ Duyệt &amp; Chuyển bếp
                          </button>
                          <button
                            type="button"
                            className="btn-danger btn-xs"
                            onClick={() => handleReject(go.id)}
                          >
                            Từ chối
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <h3 className="card-heading">📱 Mã QR Đặt món tại từng Bàn</h3>
        <p style={{ color: "#64748b", fontSize: "0.88rem", marginBottom: "14px" }}>
          Khách quét mã QR hoặc bấm &quot;Mở trang khách gọi món&quot; để tự chọn đồ uống gửi về quầy duyệt.
        </p>

        <div className="chintyn-feature-grid">
          {tokens.map((t) => {
            const url = buildGuestUrl(t.token);
            return (
              <div
                key={t.id}
                className="card"
                style={{ textAlign: "center", padding: "16px", boxShadow: "none" }}
              >
                <strong style={{ fontSize: "1.05rem" }}>🪑 Bàn {t.tableNumber}</strong>
                <div style={{ margin: "10px 0" }}>
                  <img
                    src={generateQrDataUrl(url, 170)}
                    alt={`QR Bàn ${t.tableNumber}`}
                    style={{
                      width: "170px",
                      height: "170px",
                      borderRadius: "10px",
                      border: "1px solid #e2e8f0",
                    }}
                  />
                </div>
                <div style={{ fontSize: "0.75rem", color: "#64748b", marginBottom: "10px" }}>
                  Token: <code>{t.token}</code>
                </div>
                <div style={{ display: "flex", gap: "8px", justifyContent: "center", flexWrap: "wrap" }}>
                  <a
                    href={url}
                    target="_blank"
                    rel="noreferrer"
                    className="btn-primary btn-xs"
                  >
                    Mở trang gọi món ↗
                  </a>
                  <button
                    type="button"
                    className="btn-secondary btn-xs"
                    onClick={() => handleRegenerate(t.tableNumber)}
                  >
                    Đổi mã
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
