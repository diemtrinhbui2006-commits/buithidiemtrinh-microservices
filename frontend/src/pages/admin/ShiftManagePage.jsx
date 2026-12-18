import { useEffect, useState } from "react";
import { getCurrentUser } from "../../services/authService";
import { shiftService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function ShiftManagePage() {
  const user = getCurrentUser();
  const [shifts, setShifts] = useState([]);
  const [currentShift, setCurrentShift] = useState(null);
  const [openingCash, setOpeningCash] = useState(1000000);
  const [openNote, setOpenNote] = useState("");
  const [closingCash, setClosingCash] = useState(0);
  const [closeNote, setCloseNote] = useState("");
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setError("");
      const [all, cur] = await Promise.all([
        shiftService.getAll(),
        shiftService.getCurrent(),
      ]);
      setShifts(all || []);
      setCurrentShift(cur?.hasOpenShift ? cur.shift : null);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách ca làm việc."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleOpenShift = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      await shiftService.open({
        staffUsername: user?.username || "staff",
        staffName: user?.fullName || "Nhân viên",
        openingCash: Number(openingCash || 0),
        note: openNote.trim(),
      });
      setSuccess("Đã mở ca làm việc mới!");
      setOpenNote("");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể mở ca."));
    }
  };

  const handleCloseShift = async (e) => {
    e.preventDefault();
    if (!currentShift) return;
    setError("");
    setSuccess("");
    try {
      const closed = await shiftService.close(currentShift.id, {
        closingCash: Number(closingCash || 0),
        note: closeNote.trim(),
      });
      setSuccess(`Đã chốt ca #${closed.id} thành công!`);
      setCloseNote("");
      await loadData();
      const rep = await shiftService.getDailyReport(closed.id);
      setReport(rep);
    } catch (err) {
      setError(formatApiError(err, "Không thể chốt ca."));
    }
  };

  const viewReport = async (id) => {
    try {
      setError("");
      const rep = await shiftService.getDailyReport(id);
      setReport(rep);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải báo cáo ca."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          {!currentShift ? (
            <>
              <h3 className="card-heading">🟢 Mở ca làm việc mới</h3>
              <form onSubmit={handleOpenShift} className="admin-form">
                <p style={{ fontSize: "0.86rem", color: "#64748b" }}>
                  Nhân viên phụ trách: <strong>{user?.fullName || "Nhân viên"}</strong> (
                  {user?.username || "staff"})
                </p>
                <label>
                  Tiền quỹ đầu ca (VNĐ) *
                  <input
                    type="number"
                    min="0"
                    step="10000"
                    required
                    value={openingCash}
                    onChange={(e) => setOpeningCash(e.target.value)}
                  />
                </label>
                <label>
                  Ghi chú mở ca
                  <input
                    type="text"
                    value={openNote}
                    onChange={(e) => setOpenNote(e.target.value)}
                    placeholder="VD: Ca chiều thứ 6..."
                  />
                </label>
                <button type="submit" className="btn-primary">
                  ⏱️ Bắt đầu Ca làm việc
                </button>
              </form>
            </>
          ) : (
            <>
              <h3 className="card-heading">🟡 Ca đang mở (#{currentShift.id})</h3>
              <div style={{ fontSize: "0.9rem", marginBottom: "12px", lineHeight: 1.7 }}>
                <div>👤 Nhân viên: <strong>{currentShift.staffName}</strong></div>
                <div>🕒 Giờ mở ca: <strong>{new Date(currentShift.openedAt).toLocaleString("vi-VN")}</strong></div>
                <div>💵 Quỹ đầu ca: <strong>{formatPrice(currentShift.openingCash)}</strong></div>
              </div>
              <form onSubmit={handleCloseShift} className="admin-form">
                <label>
                  Tiền mặt kiểm thực tế cuối ca (VNĐ) *
                  <input
                    type="number"
                    min="0"
                    step="1000"
                    required
                    value={closingCash}
                    onChange={(e) => setClosingCash(e.target.value)}
                  />
                </label>
                <label>
                  Ghi chú bàn giao
                  <input
                    type="text"
                    value={closeNote}
                    onChange={(e) => setCloseNote(e.target.value)}
                    placeholder="VD: Bàn giao đủ tiền két..."
                  />
                </label>
                <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
                  <button type="submit" className="btn-danger">
                    🔒 Chốt ca &amp; Lập báo cáo
                  </button>
                  <button
                    type="button"
                    className="btn-secondary"
                    onClick={() => viewReport(currentShift.id)}
                  >
                    📊 Xem tạm tính
                  </button>
                </div>
              </form>
            </>
          )}
        </section>

        <section className="card">
          <div className="card-header-flex">
            <h3 className="card-heading">📜 Lịch sử Ca làm việc ({shifts.length})</h3>
            <button type="button" className="btn-secondary btn-sm-pad" onClick={loadData}>
              🔄 Tải lại
            </button>
          </div>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Ca</th>
                  <th>Nhân viên</th>
                  <th>Đầu ca / Dự kiến</th>
                  <th>Trạng thái</th>
                  <th>Báo cáo</th>
                </tr>
              </thead>
              <tbody>
                {shifts.map((s) => (
                  <tr key={s.id}>
                    <td>
                      <strong>#{s.id}</strong>
                      <div className="sub-text">{new Date(s.openedAt).toLocaleString("vi-VN")}</div>
                    </td>
                    <td>{s.staffName}</td>
                    <td>
                      <div>Đầu: {formatPrice(s.openingCash)}</div>
                      <div className="sub-text">
                        Thực tế: {s.closingCash != null ? formatPrice(s.closingCash) : "-"}
                      </div>
                    </td>
                    <td>
                      <span className={`status-pill ${s.status === "OPEN" ? "pending" : "completed"}`}>
                        {s.status}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn-secondary btn-xs"
                        onClick={() => viewReport(s.id)}
                      >
                        Báo cáo
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>

      {report && (
        <section className="card" style={{ marginTop: "18px", borderColor: "#2563eb" }}>
          <div className="card-header-flex">
            <h3 className="card-heading">📊 Báo cáo Chi tiết Ca #{report.shift?.id}</h3>
            <button type="button" className="btn-secondary btn-sm-pad" onClick={() => setReport(null)}>
              ✕ Đóng báo cáo
            </button>
          </div>
          <div className="stats-grid" style={{ marginTop: "10px" }}>
            <div className="stat-card">
              <span>Tổng đơn trong ca</span>
              <strong>{report.totalOrders}</strong>
            </div>
            <div className="stat-card">
              <span>Doanh thu đơn hợp lệ</span>
              <strong>{formatPrice(report.totalRevenue)}</strong>
            </div>
            <div className="stat-card">
              <span>Quỹ két dự kiến</span>
              <strong>{formatPrice(report.expectedCash)}</strong>
            </div>
            <div className="stat-card">
              <span>Chênh lệch tiền mặt</span>
              <strong style={{ color: Number(report.cashDifference) < 0 ? "#dc2626" : "#16a34a" }}>
                {formatPrice(report.cashDifference)}
              </strong>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}
