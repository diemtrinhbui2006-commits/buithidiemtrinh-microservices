import { useEffect, useState } from "react";
import { reservationService } from "../../services/operationsService";
import { tableService } from "../../services/tableService";
import { formatApiError } from "../../utils/errorHelper";

export default function ReservationManagePage() {
  const [reservations, setReservations] = useState([]);
  const [tables, setTables] = useState([]);
  const [form, setForm] = useState({
    tableNumber: "",
    customerName: "",
    customerPhone: "",
    partySize: 2,
    reservedAt: new Date(Date.now() + 3600000).toISOString().slice(0, 16),
    note: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const loadData = async () => {
    try {
      setError("");
      const [resList, tableList] = await Promise.all([
        reservationService.getAll(),
        tableService.getAll(),
      ]);
      setReservations(resList || []);
      setTables(tableList || []);
      if (!form.tableNumber && tableList?.length > 0) {
        setForm((prev) => ({ ...prev, tableNumber: String(tableList[0].tableNumber) }));
      }
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách đặt bàn."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setLoading(true);
      await reservationService.create({
        tableNumber: Number(form.tableNumber),
        customerName: form.customerName.trim(),
        customerPhone: form.customerPhone.trim(),
        partySize: Number(form.partySize || 2),
        reservedAt: form.reservedAt.length === 16 ? `${form.reservedAt}:00` : form.reservedAt,
        note: form.note.trim(),
      });
      setSuccess("Đã tạo lịch đặt bàn thành công!");
      setForm((prev) => ({ ...prev, customerName: "", customerPhone: "", note: "" }));
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể đặt bàn."));
    } finally {
      setLoading(false);
    }
  };

  const handleSeat = async (id) => {
    try {
      setError("");
      await reservationService.seat(id);
      setSuccess("Đã xác nhận khách nhận bàn (OCCUPIED).");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể nhận bàn."));
    }
  };

  const handleCancel = async (id) => {
    try {
      setError("");
      await reservationService.cancel(id);
      setSuccess("Đã hủy lịch đặt bàn.");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể hủy đặt bàn."));
    }
  };

  const handleDelete = async (id) => {
    try {
      setError("");
      await reservationService.remove(id);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa đặt bàn."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          <h3 className="card-heading">📅 Đặt bàn trước</h3>
          <form onSubmit={handleSubmit} className="admin-form">
            <label>
              Chọn bàn *
              <select
                value={form.tableNumber}
                onChange={(e) => setForm({ ...form, tableNumber: e.target.value })}
                required
              >
                <option value="">-- Chọn bàn --</option>
                {tables.map((t) => (
                  <option key={t.id} value={t.tableNumber}>
                    {t.name || `Bàn ${t.tableNumber}`} ({t.location || "Quán"} · {t.status})
                  </option>
                ))}
              </select>
            </label>

            <label>
              Tên khách hàng *
              <input
                type="text"
                required
                value={form.customerName}
                onChange={(e) => setForm({ ...form, customerName: e.target.value })}
                placeholder="VD: Nguyễn Minh Châu"
              />
            </label>

            <div className="form-row-2">
              <label>
                Số điện thoại
                <input
                  type="text"
                  value={form.customerPhone}
                  onChange={(e) => setForm({ ...form, customerPhone: e.target.value })}
                  placeholder="090xxxxxxx"
                />
              </label>
              <label>
                Số khách *
                <input
                  type="number"
                  min="1"
                  required
                  value={form.partySize}
                  onChange={(e) => setForm({ ...form, partySize: e.target.value })}
                />
              </label>
            </div>

            <label>
              Thời gian hẹn *
              <input
                type="datetime-local"
                required
                value={form.reservedAt}
                onChange={(e) => setForm({ ...form, reservedAt: e.target.value })}
              />
            </label>

            <label>
              Ghi chú
              <input
                type="text"
                value={form.note}
                onChange={(e) => setForm({ ...form, note: e.target.value })}
                placeholder="VD: Ngồi gần cửa sổ, có ổ điện..."
              />
            </label>

            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? "Đang lưu..." : "➕ Xác nhận đặt bàn"}
            </button>
          </form>
        </section>

        <section className="card">
          <div className="card-header-flex">
            <h3 className="card-heading">📋 Danh sách đặt bàn ({reservations.length})</h3>
            <button type="button" className="btn-secondary btn-sm-pad" onClick={loadData}>
              🔄 Tải lại
            </button>
          </div>

          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Bàn</th>
                  <th>Khách hàng</th>
                  <th>Giờ hẹn</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {reservations.length === 0 ? (
                  <tr>
                    <td colSpan="5" className="empty-cell">Chưa có lịch đặt bàn nào.</td>
                  </tr>
                ) : (
                  reservations.map((r) => (
                    <tr key={r.id}>
                      <td>
                        <strong>{r.tableName || `Bàn ${r.tableNumber}`}</strong>
                        <div className="sub-text">{r.partySize} khách</div>
                      </td>
                      <td>
                        <strong>{r.customerName}</strong>
                        <div className="sub-text">{r.customerPhone || "-"}</div>
                        {r.note && <div className="sub-text">{r.note}</div>}
                      </td>
                      <td>{new Date(r.reservedAt).toLocaleString("vi-VN")}</td>
                      <td>
                        <span
                          className={`status-pill ${
                            r.status === "SEATED"
                              ? "completed"
                              : r.status === "CANCELLED"
                              ? "cancelled"
                              : "pending"
                          }`}
                        >
                          {r.status}
                        </span>
                      </td>
                      <td>
                        <div className="action-btn-group">
                          {r.status === "BOOKED" && (
                            <>
                              <button
                                type="button"
                                className="btn-primary btn-xs"
                                onClick={() => handleSeat(r.id)}
                              >
                                Nhận bàn
                              </button>
                              <button
                                type="button"
                                className="btn-secondary btn-xs"
                                onClick={() => handleCancel(r.id)}
                              >
                                Hủy
                              </button>
                            </>
                          )}
                          <button
                            type="button"
                            className="btn-danger btn-xs"
                            onClick={() => handleDelete(r.id)}
                          >
                            Xóa
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  );
}
