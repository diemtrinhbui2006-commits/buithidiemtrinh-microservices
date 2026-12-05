export default function ThermalReceiptModal({ order, cashGiven = 0, onClose }) {
  if (!order) return null;

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const formatDate = (value) => {
    const d = value ? new Date(value) : new Date();
    return d.toLocaleString("vi-VN");
  };

  const totalAmount = Number(order.totalAmount || 0);
  const paid = Number(cashGiven || 0);
  const changeAmount = paid > totalAmount ? paid - totalAmount : 0;

  return (
    <div className="receipt-modal-backdrop" onClick={onClose}>
      <div
        className="receipt-modal-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="receipt-paper" id="thermalReceiptPaper">
          <h2>☕ TRINH&apos;S TEA &amp; COFFEE</h2>
          <p className="receipt-center">Hệ Thống Quản Lý Quán Nước &amp; Trà Sữa</p>
          <div className="receipt-divider" />
          <p>
            <strong>PHIẾU GỌI MÓN / HÓA ĐƠN</strong>
          </p>
          <p>
            Mã phiếu: <strong>{order.orderCode}</strong> |{" "}
            {order.tableNumber ? `Bàn ${order.tableNumber}` : "Mang về"}
          </p>
          <p>Khách hàng: {order.customerName || "Khách lẻ"}</p>
          <p>Thời gian: {formatDate(order.createdAt)}</p>
          <p>Trạng thái: {order.status}</p>

          <div className="receipt-divider" />
          <table className="receipt-items-table">
            <thead>
              <tr>
                <th align="left">Tên món</th>
                <th align="center">SL</th>
                <th align="right">Tiền</th>
              </tr>
            </thead>
            <tbody>
              {(order.items || []).map((item, idx) => (
                <tr key={idx}>
                  <td>
                    <div>{item.productName}</div>
                    <small>
                      Size {item.size} · Đường {item.sugarLevel} · Đá{" "}
                      {item.iceLevel}
                      {item.toppingNotes ? ` · ${item.toppingNotes}` : ""}
                    </small>
                  </td>
                  <td align="center">{item.quantity}</td>
                  <td align="right">{formatPrice(item.subtotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <div className="receipt-divider" />
          <div className="receipt-sum-row receipt-sum-total">
            <span>TỔNG TIỀN:</span>
            <span>{formatPrice(totalAmount)}</span>
          </div>

          {paid > 0 && (
            <>
              <div className="receipt-sum-row">
                <span>Tiền khách đưa:</span>
                <span>{formatPrice(paid)}</span>
              </div>
              <div className="receipt-sum-row">
                <span>Tiền thối lại:</span>
                <span>{formatPrice(changeAmount)}</span>
              </div>
            </>
          )}

          <div className="receipt-divider" />
          <p className="receipt-center">Cảm ơn Quý khách &amp; Hẹn gặp lại!</p>
          <p className="receipt-center">WiFi: TrinhCoffee - Pass: 88888888</p>
        </div>

        <div className="receipt-modal-actions">
          <button
            type="button"
            className="btn-primary"
            onClick={() => window.print()}
          >
            🖨️ In hóa đơn
          </button>
          <button type="button" className="btn-secondary" onClick={onClose}>
            Đóng
          </button>
        </div>
      </div>
    </div>
  );
}
