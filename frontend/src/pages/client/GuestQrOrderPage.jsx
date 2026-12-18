import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { menuService } from "../../services/menuService";
import { qrOrderService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function GuestQrOrderPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token") || "";

  const [tableInfo, setTableInfo] = useState(null);
  const [menuItems, setMenuItems] = useState([]);
  const [cart, setCart] = useState([]);
  const [customerName, setCustomerName] = useState("");
  const [customerPhone, setCustomerPhone] = useState("");
  const [note, setNote] = useState("");
  const [submittedOrder, setSubmittedOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  useEffect(() => {
    const init = async () => {
      if (!token) {
        setError("Thiếu mã QR bàn (?token=...). Vui lòng quét lại mã QR tại bàn.");
        setLoading(false);
        return;
      }
      try {
        setLoading(true);
        const [info, items] = await Promise.all([
          qrOrderService.validateGuestToken(token),
          menuService.getAll(),
        ]);
        setTableInfo(info);
        setMenuItems((items || []).filter((it) => it.isAvailable !== false));
      } catch (err) {
        setError(formatApiError(err, "Mã QR không hợp lệ hoặc đã hết hạn."));
      } finally {
        setLoading(false);
      }
    };
    init();
  }, [token]);

  const addItem = (item) => {
    setCart((prev) => {
      const idx = prev.findIndex((x) => x.menuItemId === item.id);
      if (idx >= 0) {
        const next = [...prev];
        next[idx] = { ...next[idx], quantity: next[idx].quantity + 1 };
        return next;
      }
      return [
        ...prev,
        {
          menuItemId: item.id,
          name: item.name,
          price: item.price,
          quantity: 1,
          size: "M",
          sugarLevel: "100%",
          iceLevel: "100%",
        },
      ];
    });
  };

  const updateQty = (menuItemId, delta) => {
    setCart((prev) =>
      prev
        .map((x) =>
          x.menuItemId === menuItemId ? { ...x, quantity: x.quantity + delta } : x
        )
        .filter((x) => x.quantity > 0)
    );
  };

  const totalAmount = cart.reduce(
    (sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1),
    0
  );

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (cart.length === 0) return;
    setError("");
    try {
      const res = await qrOrderService.submitGuestOrder(token, {
        customerName: customerName.trim() || `Khách bàn ${tableInfo?.tableNumber}`,
        customerPhone: customerPhone.trim(),
        note: note.trim(),
        items: cart.map((c) => ({
          menuItemId: c.menuItemId,
          quantity: c.quantity,
          size: c.size,
          sugarLevel: c.sugarLevel,
          iceLevel: c.iceLevel,
        })),
      });
      setSubmittedOrder(res);
      setCart([]);
    } catch (err) {
      setError(formatApiError(err, "Không thể gửi yêu cầu gọi món."));
    }
  };

  if (loading) {
    return (
      <div className="guest-shell">
        <div className="guest-wrap">Đang kiểm tra mã QR bàn...</div>
      </div>
    );
  }

  return (
    <div className="guest-shell">
      <div className="guest-wrap">
        <header className="guest-banner">
          <h1>☕ MỘC LAM COFFEE &amp; TEA</h1>
          <p style={{ fontSize: "0.88rem", color: "#cbd5e1" }}>
            Hệ thống Tự gọi món tại bàn bằng QR
          </p>
          {tableInfo && (
            <div className="guest-badge">
              🪑 {tableInfo.tableName || `Bàn ${tableInfo.tableNumber}`} ·{" "}
              {tableInfo.location || "Quán"}
            </div>
          )}
        </header>

        {error && <div className="error-box">⚠️ {error}</div>}

        {submittedOrder && (
          <div className="success-box" style={{ marginBottom: "16px" }}>
            ✅ Đã gửi yêu cầu gọi món (#{submittedOrder.id}) tới quầy thu ngân! Vui
            lòng đợi nhân viên xác nhận và pha chế.
          </div>
        )}

        {tableInfo && (
          <>
            <form onSubmit={handleSubmit} className="card" style={{ marginBottom: "16px" }}>
              <h3 className="card-heading">1. Thông tin của bạn</h3>
              <div className="form-row-2" style={{ marginBottom: "10px" }}>
                <input
                  type="text"
                  placeholder="Tên bạn (tùy chọn)"
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                  style={{ padding: "8px 10px", borderRadius: "8px", border: "1px solid #cbd5e1" }}
                />
                <input
                  type="text"
                  placeholder="Số điện thoại (tùy chọn)"
                  value={customerPhone}
                  onChange={(e) => setCustomerPhone(e.target.value)}
                  style={{ padding: "8px 10px", borderRadius: "8px", border: "1px solid #cbd5e1" }}
                />
              </div>
              <input
                type="text"
                placeholder="Ghi chú chung (vd: Ít ngọt, mang ra cùng lúc...)"
                value={note}
                onChange={(e) => setNote(e.target.value)}
                style={{ width: "100%", padding: "8px 10px", borderRadius: "8px", border: "1px solid #cbd5e1" }}
              />

              {cart.length > 0 && (
                <div style={{ marginTop: "14px", paddingTop: "12px", borderTop: "1px dashed #cbd5e1" }}>
                  <h4 style={{ marginBottom: "8px" }}>
                    🛒 Món đã chọn ({cart.reduce((s, i) => s + i.quantity, 0)})
                  </h4>
                  {cart.map((c) => (
                    <div
                      key={c.menuItemId}
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        marginBottom: "8px",
                      }}
                    >
                      <span>
                        <strong>{c.name}</strong> ({formatPrice(c.price)})
                      </span>
                      <div style={{ display: "flex", gap: "8px", alignItems: "center" }}>
                        <button
                          type="button"
                          className="btn-secondary btn-xs"
                          onClick={() => updateQty(c.menuItemId, -1)}
                        >
                          -
                        </button>
                        <strong>{c.quantity}</strong>
                        <button
                          type="button"
                          className="btn-secondary btn-xs"
                          onClick={() => updateQty(c.menuItemId, 1)}
                        >
                          +
                        </button>
                      </div>
                    </div>
                  ))}

                  <div
                    style={{
                      display: "flex",
                      justifyContent: "space-between",
                      alignItems: "center",
                      marginTop: "12px",
                    }}
                  >
                    <strong>Tạm tính: {formatPrice(totalAmount)}</strong>
                    <button type="submit" className="btn-primary">
                      🚀 Gửi đơn tới Quầy
                    </button>
                  </div>
                </div>
              )}
            </form>

            <section className="card">
              <h3 className="card-heading">2. Thực đơn Đồ uống</h3>
              <div style={{ display: "grid", gap: "10px" }}>
                {menuItems.map((item) => {
                  const hasRealImage =
                    item.imageUrl && !item.imageUrl.includes("example.com");
                  return (
                    <div
                      key={item.id}
                      style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        gap: "12px",
                        padding: "10px",
                        border: "1px solid #e2e8f0",
                        borderRadius: "12px",
                      }}
                    >
                      <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                        {hasRealImage ? (
                          <img
                            src={item.imageUrl}
                            alt={item.name}
                            className="guest-item-thumb"
                            onError={(e) => {
                              e.currentTarget.style.display = "none";
                            }}
                          />
                        ) : (
                          <div className="guest-item-thumb guest-item-placeholder">☕</div>
                        )}
                        <div>
                          <strong>{item.name}</strong>
                          <div className="sub-text">{item.categoryName}</div>
                          <strong style={{ color: "#2563eb" }}>
                            {formatPrice(item.price)}
                          </strong>
                        </div>
                      </div>
                      <button
                        type="button"
                        className="btn-primary btn-xs"
                        onClick={() => addItem(item)}
                      >
                        + Chọn
                      </button>
                    </div>
                  );
                })}
              </div>
            </section>
          </>
        )}
      </div>
    </div>
  );
}
