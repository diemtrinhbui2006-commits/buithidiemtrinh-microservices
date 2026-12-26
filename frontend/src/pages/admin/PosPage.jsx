import { useEffect, useState } from "react";
import ThermalReceiptModal from "../../components/ThermalReceiptModal";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { customerService, promotionService } from "../../services/operationsService";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { tableService } from "../../services/tableService";
import { formatApiError } from "../../utils/errorHelper";
import { computeSizePrice } from "../../utils/sizePricing";

const CASH_DENOMINATIONS = [10000, 20000, 50000, 100000, 200000, 500000];

export default function PosPage() {
  const [posStep, setPosStep] = useState("MAP"); // MAP | ORDER
  const [checkoutStage, setCheckoutStage] = useState("REVIEW"); // REVIEW | CHECKOUT
  const [tables, setTables] = useState([]);
  const [categories, setCategories] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [customers, setCustomers] = useState([]);

  const [tableFilter, setTableFilter] = useState("ALL");
  const [selectedTableNumber, setSelectedTableNumber] = useState(1);
  const [activeCategory, setActiveCategory] = useState("ALL");
  const [searchKeyword, setSearchKeyword] = useState("");

  const [cart, setCart] = useState([]);
  const [selectedCustomerId, setSelectedCustomerId] = useState("");
  const [customerName, setCustomerName] = useState("Khách tại quán");
  const [promoCodeInput, setPromoCodeInput] = useState("");
  const [appliedPromo, setAppliedPromo] = useState(null);
  const [promoFeedback, setPromoFeedback] = useState("");

  const [paymentMethod, setPaymentMethod] = useState("CASH");
  const [cashGiven, setCashGiven] = useState(0);
  const [receiptCashGiven, setReceiptCashGiven] = useState(0);

  const [size, setSize] = useState("L");
  const [sugarLevel, setSugarLevel] = useState("100%");
  const [iceLevel, setIceLevel] = useState("100%");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [receiptOrder, setReceiptOrder] = useState(null);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const loadPosData = async () => {
    try {
      const [tData, cData, mData, custRes] = await Promise.all([
        tableService.getAll(),
        categoryService.getAll(),
        menuService.getAll(),
        customerService.getAll().catch(() => []),
      ]);
      setTables(tData || []);
      setCategories(cData || []);
      setMenuItems(mData || []);
      setCustomers(custRes || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải dữ liệu POS."));
    }
  };

  useEffect(() => {
    loadPosData();
  }, []);

  const filteredTables = tables.filter((t) =>
    tableFilter === "ALL" ? true : t.status === tableFilter
  );

  const emptyCount = tables.filter((t) => t.status === "EMPTY").length;
  const occupiedCount = tables.filter((t) => t.status === "OCCUPIED").length;
  const reservedCount = tables.filter((t) => t.status === "RESERVED").length;

  const filteredItems = menuItems.filter((item) => {
    const matchCategory =
      activeCategory === "ALL" ||
      Number(item.categoryId) === Number(activeCategory);
    const kw = searchKeyword.trim().toLowerCase();
    const matchSearch =
      !kw ||
      (item.name || "").toLowerCase().includes(kw) ||
      (item.categoryName || "").toLowerCase().includes(kw);
    return matchCategory && matchSearch;
  });

  const openOrderForTable = (tableNum) => {
    setSelectedTableNumber(tableNum);
    setCheckoutStage("REVIEW");
    setPosStep("ORDER");
  };

  const addItemToPosCart = (item) => {
    if (item.isAvailable === false) return;
    const unitPrice = computeSizePrice(item.price, size, item.categoryName);
    setCart((prev) => {
      const idx = prev.findIndex(
        (x) =>
          x.menuItemId === item.id &&
          x.size === size &&
          x.sugarLevel === sugarLevel &&
          x.iceLevel === iceLevel
      );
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
          price: unitPrice,
          quantity: 1,
          size,
          sugarLevel,
          iceLevel,
          toppingNotes: "",
        },
      ];
    });
  };

  const updateCartQty = (idx, delta) => {
    setCart((prev) =>
      prev
        .map((it, i) =>
          i === idx ? { ...it, quantity: it.quantity + delta } : it
        )
        .filter((it) => it.quantity > 0)
    );
  };

  const subtotalAmount = cart.reduce(
    (sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1),
    0
  );

  const discountAmount = appliedPromo
    ? Math.min(Number(appliedPromo.discountAmount || 0), subtotalAmount)
    : 0;
  const totalAmount = Math.max(0, subtotalAmount - discountAmount);
  const changeReturn = cashGiven > totalAmount ? cashGiven - totalAmount : 0;

  const handleApplyPromo = async () => {
    if (!promoCodeInput.trim()) {
      setAppliedPromo(null);
      setPromoFeedback("");
      return;
    }
    try {
      setPromoFeedback("");
      const res = await promotionService.validate(
        promoCodeInput.trim(),
        subtotalAmount
      );
      setAppliedPromo(res);
      setPromoFeedback(
        `✅ Áp dụng ${res.code} (-${formatPrice(res.discountAmount)})`
      );
    } catch (err) {
      setAppliedPromo(null);
      setPromoFeedback(`⚠️ ${formatApiError(err, "Mã không hợp lệ")}`);
    }
  };

  const handleClearPromo = () => {
    setPromoCodeInput("");
    setAppliedPromo(null);
    setPromoFeedback("");
  };

  const handleSelectCustomer = (custId) => {
    setSelectedCustomerId(custId);
    const found = customers.find((c) => Number(c.id) === Number(custId));
    if (found) {
      setCustomerName(found.name);
    } else {
      setCustomerName("Khách tại quán");
    }
  };

  const submitPosOrder = async (completeImmediately) => {
    if (cart.length === 0) {
      setError("Vui lòng chọn ít nhất 1 món vào phiếu gọi món!");
      return;
    }
    setError("");
    try {
      setLoading(true);
      const selectedCustomer = customers.find(
        (c) => Number(c.id) === Number(selectedCustomerId)
      );
      const payload = {
        tableNumber: selectedTableNumber ? Number(selectedTableNumber) : null,
        customerName: customerName.trim() || "Khách tại quán",
        customerPhone: selectedCustomer?.phone || "",
        orderType: selectedTableNumber ? "DINE_IN" : "TAKE_AWAY",
        items: cart.map((item) => ({
          menuItemId: item.menuItemId,
          quantity: item.quantity,
          size: item.size,
          sugarLevel: item.sugarLevel,
          iceLevel: item.iceLevel,
          toppingNotes: item.toppingNotes || "",
        })),
      };

      const paidCash = Number(cashGiven || 0);
      let created = await orderService.create(payload);
      if (completeImmediately && created?.orderId) {
        const payRes = await paymentService.create({
          orderId: created.orderId,
          paymentMethod,
          note: `Thanh toán tại quầy POS (${paymentMethod})`,
          promotionCode: appliedPromo ? appliedPromo.code : null,
          customerId: selectedCustomerId ? Number(selectedCustomerId) : null,
        });
        created = {
          ...created,
          status: "COMPLETED",
          totalAmount: payRes?.amount ?? created.totalAmount,
        };
      }

      setReceiptCashGiven(paidCash);
      setReceiptOrder(created);
      setCart([]);
      setCashGiven(0);
      setAppliedPromo(null);
      setPromoCodeInput("");
      setPromoFeedback("");
      setSelectedCustomerId("");
      setCheckoutStage("REVIEW");
      await loadPosData();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo phiếu gọi món POS."));
    } finally {
      setLoading(false);
    }
  };

  if (posStep === "MAP") {
    return (
      <div>
        {error && <div className="error-box">⚠️ {error}</div>}

        <div className="pos-map-hero">
          <div className="chintyn-hub-header">
            <div>
              <p className="chintyn-hub-eyebrow">MỘC LAM COFFEE · BÁN HÀNG</p>
              <h2>Chọn bàn phục vụ</h2>
              <p>Chọn một bàn để xem thực đơn và bắt đầu gọi món</p>
            </div>
            <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
              <button
                type="button"
                className="btn-secondary"
                onClick={loadPosData}
              >
                🔄 Tải lại bàn
              </button>
              <button
                type="button"
                className="pos-amber-btn"
                style={{ width: "auto", padding: "10px 18px" }}
                onClick={() => openOrderForTable("")}
              >
                🛍️ Tạo đơn Mang về
              </button>
            </div>
          </div>

          <div
            style={{
              display: "flex",
              gap: "12px",
              flexWrap: "wrap",
              alignItems: "center",
              justifyContent: "space-between",
              marginTop: "14px",
              padding: "10px 14px",
              background: "#f8fafc",
              borderRadius: "12px",
              border: "1px solid #e2e8f0",
            }}
          >
            <div style={{ display: "flex", gap: "14px", flexWrap: "wrap", fontSize: "0.86rem", fontWeight: 700 }}>
              <span style={{ color: "#16a34a" }}>🟢 Bàn trống: {emptyCount}</span>
              <span style={{ color: "#ea580c" }}>🟠 Có khách: {occupiedCount}</span>
              <span style={{ color: "#ca8a04" }}>🟡 Đã đặt trước: {reservedCount}</span>
            </div>

            <div className="table-filter-pills">
              {[
                { key: "ALL", label: "Tất cả" },
                { key: "EMPTY", label: "Bàn trống" },
                { key: "OCCUPIED", label: "Có khách" },
                { key: "RESERVED", label: "Đã đặt trước" },
              ].map((st) => (
                <button
                  type="button"
                  key={st.key}
                  className={`filter-pill ${tableFilter === st.key ? "active" : ""}`}
                  onClick={() => setTableFilter(st.key)}
                >
                  {st.label}
                </button>
              ))}
            </div>
          </div>

          <div className="pos-map-grid">
            <button
              type="button"
              className="pos-map-card"
              style={{ borderColor: "#f59e0b", background: "#fffbeb" }}
              onClick={() => openOrderForTable("")}
            >
              <strong style={{ fontSize: "1.05rem" }}>🛍️ Mang về</strong>
              <span style={{ fontSize: "0.82rem", color: "#b45309", fontWeight: 600 }}>
                Không cần chọn bàn
              </span>
              <span style={{ fontSize: "0.78rem", color: "#475569" }}>
                Bấm để gọi món →
              </span>
            </button>

            {filteredTables.map((t) => (
              <button
                type="button"
                key={t.id}
                className={`pos-map-card ${(t.status || "EMPTY").toLowerCase()}`}
                onClick={() => openOrderForTable(t.tableNumber)}
              >
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <strong style={{ fontSize: "1.02rem" }}>
                    {t.name || `Bàn ${t.tableNumber}`}
                  </strong>
                  <span style={{ fontSize: "0.74rem", fontWeight: 700 }}>
                    {t.status === "EMPTY"
                      ? "Trống"
                      : t.status === "OCCUPIED"
                      ? "Có khách"
                      : "Đã đặt"}
                  </span>
                </div>
                <span style={{ fontSize: "0.82rem", color: "#475569" }}>
                  📍 {t.location || "Tầng 1"} · {t.capacity || 4} ghế
                </span>
                <span style={{ fontSize: "0.76rem", fontWeight: 700, color: "#0f172a" }}>
                  Bấm để gọi món →
                </span>
              </button>
            ))}
          </div>
        </div>

        <ThermalReceiptModal
          order={receiptOrder}
          cashGiven={receiptCashGiven}
          onClose={() => setReceiptOrder(null)}
        />
      </div>
    );
  }

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}

      <div className="pos-order-toolbar">
        <div style={{ display: "flex", alignItems: "center", gap: "12px", flexWrap: "wrap" }}>
          <button
            type="button"
            className="chintyn-back-btn"
            onClick={() => setPosStep("MAP")}
          >
            ‹ Chọn bàn khác
          </button>
          <strong style={{ fontSize: "1rem", color: "#0f172a" }}>
            {selectedTableNumber ? `🪑 Bàn ${selectedTableNumber}` : "🛍️ Đơn Mang về"}
          </strong>
        </div>
        <span style={{ fontSize: "0.85rem", color: "#64748b" }}>
          Chọn danh mục hoặc tìm tên món để gọi món
        </span>
      </div>

      <div className="pos-container">
        {/* CỘT 1: CHỌN NHANH BÀN */}
        <section className="pos-panel">
          <div className="pos-panel-head">
            <h3>1. Chuyển bàn</h3>
            <div className="table-filter-pills">
              {["ALL", "EMPTY", "OCCUPIED", "RESERVED"].map((st) => (
                <button
                  type="button"
                  key={st}
                  className={`filter-pill ${tableFilter === st ? "active" : ""}`}
                  onClick={() => setTableFilter(st)}
                >
                  {st === "ALL"
                    ? "Tất cả"
                    : st === "EMPTY"
                    ? "Trống"
                    : st === "OCCUPIED"
                    ? "Có khách"
                    : "Đã đặt"}
                </button>
              ))}
            </div>
          </div>

          <div className="pos-tables-grid">
            <button
              type="button"
              className={`pos-table-tile takeaway ${
                selectedTableNumber === "" ? "selected" : ""
              }`}
              onClick={() => setSelectedTableNumber("")}
            >
              <strong>🛍️ Mang về</strong>
              <small>Take Away</small>
            </button>

            {filteredTables.map((t) => (
              <button
                type="button"
                key={t.id}
                className={`pos-table-tile status-${t.status?.toLowerCase()} ${
                  Number(selectedTableNumber) === Number(t.tableNumber)
                    ? "selected"
                    : ""
                }`}
                onClick={() => setSelectedTableNumber(t.tableNumber)}
              >
                <strong>{t.name || `Bàn ${t.tableNumber}`}</strong>
                <small>{t.location || "Quán"}</small>
                <span className="tile-status">{t.status}</span>
              </button>
            ))}
          </div>
        </section>

        {/* CỘT 2: THỰC ĐƠN & TÙY CHỌN PHA CHẾ */}
        <section className="pos-panel">
          <div className="pos-panel-head">
            <h3>2. Thực đơn món uống</h3>
            <input
              type="text"
              className="pos-search-input"
              placeholder="🔍 Tìm kiếm món ăn, đồ uống theo tên..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
            />
          </div>

          <div className="pos-option-bar">
            <label>
              Size:
              <select value={size} onChange={(e) => setSize(e.target.value)}>
                <option value="M">M (500ml · -4k)</option>
                <option value="L">L (700ml · Chuẩn)</option>
                <option value="XL">XL (1000ml · +8k)</option>
                <option value="2XL">2XL (1300ml · +15k)</option>
              </select>
            </label>
            <label>
              Đường:
              <select
                value={sugarLevel}
                onChange={(e) => setSugarLevel(e.target.value)}
              >
                <option value="0%">0%</option>
                <option value="30%">30%</option>
                <option value="50%">50%</option>
                <option value="70%">70%</option>
                <option value="100%">100%</option>
              </select>
            </label>
            <label>
              Đá:
              <select
                value={iceLevel}
                onChange={(e) => setIceLevel(e.target.value)}
              >
                <option value="0%">0%</option>
                <option value="50%">50%</option>
                <option value="100%">100%</option>
              </select>
            </label>
          </div>

          <div className="category-tabs">
            <button
              type="button"
              className={`tab-btn ${activeCategory === "ALL" ? "active" : ""}`}
              onClick={() => setActiveCategory("ALL")}
            >
              Tất cả
            </button>
            {categories.map((cat) => (
              <button
                type="button"
                key={cat.id}
                className={`tab-btn ${
                  Number(activeCategory) === Number(cat.id) ? "active" : ""
                }`}
                onClick={() => setActiveCategory(cat.id)}
              >
                {cat.name}
              </button>
            ))}
          </div>

          <div className="pos-menu-grid">
            {filteredItems.map((item) => {
              const hasRealImage =
                item.imageUrl && !item.imageUrl.includes("example.com");
              return (
                <button
                  type="button"
                  key={item.id}
                  className={`pos-product-btn ${
                    item.isAvailable === false ? "disabled" : ""
                  }`}
                  onClick={() => addItemToPosCart(item)}
                  disabled={item.isAvailable === false}
                >
                  <div className="pos-prod-img-wrap">
                    {hasRealImage ? (
                      <img
                        src={item.imageUrl}
                        alt={item.name}
                        className="pos-prod-img"
                        onError={(e) => {
                          e.currentTarget.style.display = "none";
                        }}
                      />
                    ) : (
                      <div className="pos-prod-placeholder">☕</div>
                    )}
                  </div>
                  <span className="pos-prod-cat">
                    {item.categoryName || "Đồ uống"}
                  </span>
                  <strong className="pos-prod-name">{item.name}</strong>
                  <span className="pos-prod-price" style={{ color: "#d97706" }}>
                    {item.isAvailable === false
                      ? "Hết hàng"
                      : `${formatPrice(computeSizePrice(item.price, size, item.categoryName))} · Còn ${item.stockQuantity ?? 50}`}
                  </span>
                </button>
              );
            })}
          </div>
        </section>

        {/* CỘT 3: HÓA ĐƠN & THANH TOÁN 2 BƯỚC GIỐNG CHINTYN */}
        <section className="pos-panel pos-checkout-panel">
          <div className="pos-checkout-head">
            <h3>
              {selectedTableNumber
                ? `🧾 Bàn ${selectedTableNumber}`
                : "🛍️ Đơn Mang về"}
            </h3>
            <select
              value={selectedCustomerId}
              onChange={(e) => handleSelectCustomer(e.target.value)}
              style={{
                width: "100%",
                padding: "7px 10px",
                borderRadius: "8px",
                border: "1px solid #cbd5e1",
                marginBottom: "6px",
                fontSize: "0.84rem",
              }}
            >
              <option value="">-- Khách vãng lai (không tích điểm) --</option>
              {customers.map((c) => (
                <option key={c.id} value={c.id}>
                  👤 {c.name} ({c.phone}) · {c.loyaltyPoints} điểm
                </option>
              ))}
            </select>
            <input
              type="text"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
              placeholder="Tên khách hàng..."
            />
          </div>

          {checkoutStage === "REVIEW" ? (
            <>
              <div className="cart-list">
                {cart.length === 0 ? (
                  <div className="cart-empty">Bấm vào món bên cạnh để thêm vào bill</div>
                ) : (
                  cart.map((item, idx) => (
                    <div className="cart-item" key={idx}>
                      <div className="cart-item-head">
                        <div>
                          <strong>{item.name}</strong>
                          <div className="cart-item-meta">
                            Size {item.size} · Đường {item.sugarLevel} · Đá{" "}
                            {item.iceLevel}
                          </div>
                        </div>
                        <button
                          type="button"
                          className="btn-remove"
                          onClick={() => updateCartQty(idx, -item.quantity)}
                        >
                          ✕
                        </button>
                      </div>
                      <div className="cart-item-foot">
                        <div className="qty-controls">
                          <button
                            type="button"
                            onClick={() => updateCartQty(idx, -1)}
                          >
                            -
                          </button>
                          <span>{item.quantity}</span>
                          <button
                            type="button"
                            onClick={() => updateCartQty(idx, 1)}
                          >
                            +
                          </button>
                        </div>
                        <span className="cart-item-subtotal">
                          {formatPrice(item.price * item.quantity)}
                        </span>
                      </div>
                    </div>
                  ))
                )}
              </div>

              <div className="pos-cash-box">
                <div className="summary-row">
                  <span>Tổng tiền món:</span>
                  <strong style={{ color: "#d97706", fontSize: "1.1rem" }}>
                    {formatPrice(subtotalAmount)}
                  </strong>
                </div>
              </div>

              <div className="pos-submit-group">
                <button
                  type="button"
                  className="pos-amber-btn"
                  disabled={loading || cart.length === 0}
                  onClick={() => setCheckoutStage("CHECKOUT")}
                >
                  Xác nhận món · Tiếp tục thanh toán →
                </button>
                <button
                  type="button"
                  className="btn-secondary"
                  style={{ width: "100%" }}
                  disabled={loading || cart.length === 0}
                  onClick={() => submitPosOrder(false)}
                >
                  🧾 Tạo phiếu pha chế (chưa thu tiền)
                </button>
              </div>
            </>
          ) : (
            <div className="pos-cash-box">
              <button
                type="button"
                className="chintyn-back-btn"
                style={{ marginBottom: "10px", width: "fit-content" }}
                onClick={() => setCheckoutStage("REVIEW")}
              >
                ‹ Quay lại xem món
              </button>

              <h4 style={{ fontSize: "0.95rem", fontWeight: 800, marginBottom: "8px" }}>
                Thanh toán hóa đơn
              </h4>

              <div className="pos-pay-method-list">
                {[
                  {
                    key: "CASH",
                    icon: "💵",
                    label: "Tiền mặt",
                    desc: "Nhận tiền và tính tiền thối",
                  },
                  {
                    key: "VNPAY_QR",
                    icon: "🏦",
                    label: "Chuyển khoản Techcombank",
                    desc: "Quét mã QR ngân hàng",
                  },
                  {
                    key: "MOMO_QR",
                    icon: "📱",
                    label: "Ví điện tử (MoMo)",
                    desc: "Quét mã QR ví điện tử",
                  },
                  {
                    key: "CARD",
                    icon: "💳",
                    label: "Thẻ ngân hàng",
                    desc: "Thanh toán qua máy POS thẻ",
                  },
                ].map((m) => (
                  <button
                    type="button"
                    key={m.key}
                    className={`pos-pay-method-btn ${paymentMethod === m.key ? "active" : ""}`}
                    onClick={() => setPaymentMethod(m.key)}
                  >
                    <span style={{ fontSize: "1.2rem" }}>{m.icon}</span>
                    <span>
                      {m.label}
                      <small>{m.desc}</small>
                    </span>
                  </button>
                ))}
              </div>

              {/* Mã khuyến mãi */}
              <div style={{ display: "flex", gap: "6px", marginBottom: "6px" }}>
                <input
                  type="text"
                  placeholder="Nhập mã khuyến mãi (vd: CHINTYN10)"
                  value={promoCodeInput}
                  onChange={(e) => setPromoCodeInput(e.target.value.toUpperCase())}
                  style={{
                    flex: 1,
                    padding: "7px 10px",
                    borderRadius: "8px",
                    border: "1px solid #cbd5e1",
                    fontSize: "0.82rem",
                  }}
                />
                <button
                  type="button"
                  className="btn-secondary btn-sm-pad"
                  onClick={handleApplyPromo}
                >
                  Áp dụng
                </button>
                {appliedPromo && (
                  <button
                    type="button"
                    className="btn-secondary btn-sm-pad"
                    onClick={handleClearPromo}
                  >
                    Bỏ mã
                  </button>
                )}
              </div>
              {promoFeedback && (
                <div style={{ fontSize: "0.78rem", marginBottom: "6px", fontWeight: 600 }}>
                  {promoFeedback}
                </div>
              )}

              <div className="summary-row">
                <span>Tạm tính tiền món:</span>
                <strong>{formatPrice(subtotalAmount)}</strong>
              </div>
              <div className="summary-row" style={{ color: "#d97706" }}>
                <span>Chiết khấu:</span>
                <strong>-{formatPrice(discountAmount)}</strong>
              </div>
              <div className="summary-row">
                <span>TỔNG TIỀN:</span>
                <strong style={{ color: "#d97706", fontSize: "1.15rem" }}>
                  {formatPrice(totalAmount)}
                </strong>
              </div>

              {paymentMethod === "CASH" && (
                <>
                  <div className="pos-denom-grid">
                    {CASH_DENOMINATIONS.map((val) => (
                      <button
                        type="button"
                        key={val}
                        className="pos-denom-btn"
                        onClick={() => setCashGiven((prev) => prev + val)}
                      >
                        {val.toLocaleString("vi-VN")} ₫
                      </button>
                    ))}
                    <button
                      type="button"
                      className="pos-denom-btn"
                      style={{ background: "#dcfce7", borderColor: "#86efac" }}
                      onClick={() => setCashGiven(totalAmount)}
                    >
                      Đủ tiền
                    </button>
                  </div>

                  <div className="cash-input-row" style={{ marginTop: "8px" }}>
                    <label>Khách đưa:</label>
                    <input
                      type="number"
                      step="1000"
                      value={cashGiven}
                      onChange={(e) => setCashGiven(Number(e.target.value) || 0)}
                    />
                  </div>

                  <div className="summary-row">
                    <span>Tiền thối:</span>
                    <strong style={{ color: "#16a34a" }}>
                      {formatPrice(changeReturn)}
                    </strong>
                  </div>
                </>
              )}

              {(paymentMethod === "VNPAY_QR" || paymentMethod === "MOMO_QR") && (
                <div className="pos-qr-preview-box">
                  <div style={{ fontSize: "0.82rem", fontWeight: 700 }}>
                    {paymentMethod === "VNPAY_QR"
                      ? "🏦 Quét QR Techcombank"
                      : "🟣 Quét QR Ví điện tử"}
                  </div>
                  <img
                    src={
                      paymentMethod === "VNPAY_QR"
                        ? "/images/payments/techcombank-qr.png"
                        : "/images/payments/wallet-qr.png"
                    }
                    alt="QR Thanh toán"
                  />
                  <div style={{ fontSize: "0.78rem", color: "#475569" }}>
                    Số tiền thanh toán: <strong>{formatPrice(totalAmount)}</strong>
                  </div>
                </div>
              )}

              <div className="pos-submit-group" style={{ marginTop: "12px" }}>
                <button
                  type="button"
                  className="pos-amber-btn"
                  disabled={loading || cart.length === 0}
                  onClick={() => submitPosOrder(true)}
                >
                  ✅ Hoàn tất · Thanh toán &amp; In Bill
                </button>
              </div>
            </div>
          )}
        </section>
      </div>

      <ThermalReceiptModal
        order={receiptOrder}
        cashGiven={receiptCashGiven}
        onClose={() => setReceiptOrder(null)}
      />
    </div>
  );
}
