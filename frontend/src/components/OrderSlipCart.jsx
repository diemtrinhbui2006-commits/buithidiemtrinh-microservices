export default function OrderSlipCart({
  selectedItems,
  tables,
  tableNumber,
  setTableNumber,
  customerName,
  setCustomerName,
  customerPhone,
  setCustomerPhone,
  loading,
  onUpdateQuantity,
  onUpdateNote,
  onRemoveItem,
  onCreateOrder,
}) {
  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const totalAmount = selectedItems.reduce(
    (sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1),
    0
  );

  return (
    <aside className="order-panel">
      <div className="order-panel-header">
        <h2>🧾 Phiếu gọi món</h2>
        <span className="item-count">{selectedItems.length} dòng</span>
      </div>

      <div className="order-form-grid">
        <div className="form-field">
          <label htmlFor="tableSelect">Bàn phục vụ</label>
          <select
            id="tableSelect"
            value={tableNumber}
            onChange={(e) => setTableNumber(e.target.value)}
          >
            <option value="">Mang về (Take Away)</option>
            {tables.map((t) => (
              <option key={t.id} value={t.tableNumber}>
                {t.name || `Bàn ${t.tableNumber}`} ({t.location || "Quán"}) -{" "}
                {t.status}
              </option>
            ))}
          </select>
        </div>

        <div className="form-field">
          <label htmlFor="customerName">Tên khách hàng</label>
          <input
            id="customerName"
            type="text"
            placeholder="Nhập tên của bạn..."
            value={customerName}
            onChange={(e) => setCustomerName(e.target.value)}
          />
        </div>

        <div className="form-field">
          <label htmlFor="customerPhone">Số điện thoại</label>
          <input
            id="customerPhone"
            type="text"
            placeholder="0901234567"
            value={customerPhone}
            onChange={(e) => setCustomerPhone(e.target.value)}
          />
        </div>
      </div>

      <div className="cart-list">
        {selectedItems.length === 0 ? (
          <div className="cart-empty">
            Chưa có món nào. Hãy chọn đồ uống bên danh sách thực đơn!
          </div>
        ) : (
          selectedItems.map((item, index) => (
            <div className="cart-item" key={`${item.menuItemId}-${index}`}>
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
                  onClick={() => onRemoveItem(index)}
                  title="Xóa món"
                >
                  ✕
                </button>
              </div>

              <input
                type="text"
                className="cart-note-input"
                placeholder="Ghi chú / topping thêm..."
                value={item.toppingNotes || ""}
                onChange={(e) => onUpdateNote(index, e.target.value)}
              />

              <div className="cart-item-foot">
                <div className="qty-controls">
                  <button
                    type="button"
                    onClick={() =>
                      onUpdateQuantity(index, Math.max(1, item.quantity - 1))
                    }
                  >
                    -
                  </button>
                  <span>{item.quantity}</span>
                  <button
                    type="button"
                    onClick={() => onUpdateQuantity(index, item.quantity + 1)}
                  >
                    +
                  </button>
                </div>
                <span className="cart-item-subtotal">
                  {formatPrice(Number(item.price) * Number(item.quantity))}
                </span>
              </div>
            </div>
          ))
        )}
      </div>

      <div className="order-summary">
        <div className="summary-row">
          <span>Tổng tiền dự kiến:</span>
          <strong className="total-price">{formatPrice(totalAmount)}</strong>
        </div>
        <button
          type="button"
          className="btn-order-submit"
          onClick={onCreateOrder}
          disabled={loading || selectedItems.length === 0}
        >
          {loading ? "Đang tạo phiếu..." : "Tạo phiếu gọi món"}
        </button>
      </div>
    </aside>
  );
}
