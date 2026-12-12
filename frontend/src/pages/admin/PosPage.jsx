import { useEffect, useState } from "react";
import ThermalReceiptModal from "../../components/ThermalReceiptModal";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { tableService } from "../../services/tableService";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { formatApiError } from "../../utils/errorHelper";

const CASH_DENOMINATIONS = [20000, 50000, 100000, 200000, 500000];

export default function PosPage() {
  const [tables, setTables] = useState([]);
  const [categories, setCategories] = useState([]);
  const [menuItems, setMenuItems] = useState([]);

  const [tableFilter, setTableFilter] = useState("ALL");
  const [selectedTableNumber, setSelectedTableNumber] = useState(1);
  const [activeCategory, setActiveCategory] = useState("ALL");
  const [searchKeyword, setSearchKeyword] = useState("");

  const [cart, setCart] = useState([]);
  const [customerName, setCustomerName] = useState("Khách tại quán");
  const [paymentMethod, setPaymentMethod] = useState("CASH");
  const [cashGiven, setCashGiven] = useState(0);
  const [receiptCashGiven, setReceiptCashGiven] = useState(0);

  const [size, setSize] = useState("M");
  const [sugarLevel, setSugarLevel] = useState("100%");
  const [iceLevel, setIceLevel] = useState("100%");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [receiptOrder, setReceiptOrder] = useState(null);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const loadPosData = async () => {
    try {
      const [tData, cData, mData] = await Promise.all([
        tableService.getAll(),
        categoryService.getAll(),
        menuService.getAll(),
      ]);
      setTables(tData || []);
      setCategories(cData || []);
      setMenuItems(mData || []);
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

  const addItemToPosCart = (item) => {
    if (item.isAvailable === false) return;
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
          price: item.price,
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

  const totalAmount = cart.reduce(
    (sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1),
    0
  );
  const changeReturn = cashGiven > totalAmount ? cashGiven - totalAmount : 0;

  const submitPosOrder = async (completeImmediately) => {
    if (cart.length === 0) {
      setError("Vui lòng chọn ít nhất 1 món vào phiếu gọi món!");
      return;
    }
    setError("");
    try {
      setLoading(true);
      const payload = {
        tableNumber: selectedTableNumber ? Number(selectedTableNumber) : null,
        customerName: customerName.trim() || "Khách tại quán",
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
        await paymentService.create({
          orderId: created.orderId,
          paymentMethod,
          note: `Thanh toán tại quầy POS (${paymentMethod})`,
        });
        created = { ...created, status: "COMPLETED" };
      }

      setReceiptCashGiven(paidCash);
      setReceiptOrder(created);
      setCart([]);
      setCashGiven(0);
      await loadPosData();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo phiếu gọi món POS."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}

      <div className="pos-container">
        {/* CỘT 1: SƠ ĐỒ BÀN */}
        <section className="pos-panel">
          <div className="pos-panel-head">
            <h3>1. Chọn Bàn phục vụ</h3>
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
            <h3>2. Chọn món đồ uống</h3>
            <input
              type="text"
              className="pos-search-input"
              placeholder="🔍 Tìm tên món hoặc danh mục..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
            />
          </div>

          <div className="pos-option-bar">
            <label>
              Size:
              <select value={size} onChange={(e) => setSize(e.target.value)}>
                <option value="S">S</option>
                <option value="M">M</option>
                <option value="L">L</option>
              </select>
            </label>
            <label>
              Đường:
              <select
                value={sugarLevel}
                onChange={(e) => setSugarLevel(e.target.value)}
              >
                <option value="0%">0%</option>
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
            {filteredItems.map((item) => (
              <button
                type="button"
                key={item.id}
                className={`pos-product-btn ${
                  item.isAvailable === false ? "disabled" : ""
                }`}
                onClick={() => addItemToPosCart(item)}
                disabled={item.isAvailable === false}
              >
                <span className="pos-prod-cat">
                  {item.categoryName || "Đồ uống"}
                </span>
                <strong className="pos-prod-name">{item.name}</strong>
                <span className="pos-prod-price">
                  {item.isAvailable === false
                    ? "Hết hàng"
                    : `${formatPrice(item.price)} · Còn ${item.stockQuantity ?? 50}`}
                </span>
              </button>
            ))}
          </div>
        </section>

        {/* CỘT 3: THANH TOÁN & TÍNH TIỀN THỐI */}
        <section className="pos-panel pos-checkout-panel">
          <div className="pos-checkout-head">
            <h3>
              {selectedTableNumber
                ? `🧾 Bàn ${selectedTableNumber}`
                : "🛍️ Đơn Mang về"}
            </h3>
            <input
              type="text"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
              placeholder="Tên khách hàng..."
            />
          </div>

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
              <span>TỔNG CỘNG:</span>
              <strong className="total-price">{formatPrice(totalAmount)}</strong>
            </div>

            <div className="cash-denominations">
              {CASH_DENOMINATIONS.map((val) => (
                <button
                  type="button"
                  key={val}
                  className="cash-btn"
                  onClick={() => setCashGiven((prev) => prev + val)}
                >
                  +{(val / 1000).toFixed(0)}k
                </button>
              ))}
              <button
                type="button"
                className="cash-btn cash-btn-exact"
                onClick={() => setCashGiven(totalAmount)}
              >
                Đủ tiền
              </button>
            </div>

            <div className="cash-input-row">
              <label>Phương thức:</label>
              <select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value)}
                style={{ padding: "6px 8px", borderRadius: "6px", border: "1px solid #cbd5e1" }}
              >
                <option value="CASH">💵 Tiền mặt</option>
                <option value="VNPAY_QR">📱 VNPay QR</option>
                <option value="MOMO_QR">🟣 MoMo QR</option>
                <option value="CARD">💳 Thẻ</option>
              </select>
            </div>

            <div className="cash-input-row">
              <label>Khách đưa:</label>
              <input
                type="number"
                step="1000"
                value={cashGiven}
                onChange={(e) => setCashGiven(Number(e.target.value) || 0)}
              />
            </div>

            <div className="summary-row">
              <span>Tiền thối lại:</span>
              <strong style={{ color: "#16a34a" }}>
                {formatPrice(changeReturn)}
              </strong>
            </div>
          </div>

          <div className="pos-submit-group">
            <button
              type="button"
              className="btn-primary"
              disabled={loading || cart.length === 0}
              onClick={() => submitPosOrder(false)}
            >
              🧾 Tạo phiếu pha chế
            </button>
            <button
              type="button"
              className="btn-order-submit"
              disabled={loading || cart.length === 0}
              onClick={() => submitPosOrder(true)}
            >
              💰 Thanh toán &amp; In Bill
            </button>
          </div>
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
