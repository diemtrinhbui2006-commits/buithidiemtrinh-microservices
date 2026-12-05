import { useEffect, useState } from "react";
import { tableService } from "../../services/tableService";
import { formatApiError } from "../../utils/errorHelper";

export default function TableManagePage() {
  const [tables, setTables] = useState([]);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [editingId, setEditingId] = useState(null);

  const [tableNumber, setTableNumber] = useState("");
  const [name, setName] = useState("");
  const [capacity, setCapacity] = useState("4");
  const [status, setStatus] = useState("EMPTY");
  const [location, setLocation] = useState("Tầng 1");

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const loadTables = async () => {
    try {
      const data = await tableService.getAll();
      setTables(data || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách bàn."));
    }
  };

  useEffect(() => {
    loadTables();
  }, []);

  const resetForm = () => {
    setEditingId(null);
    setTableNumber("");
    setName("");
    setCapacity("4");
    setStatus("EMPTY");
    setLocation("Tầng 1");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setLoading(true);
      const payload = {
        tableNumber: tableNumber === "" ? null : Number(tableNumber),
        name,
        capacity: capacity === "" ? null : Number(capacity),
        status,
        location,
      };
      if (editingId) {
        await tableService.update(editingId, payload);
        setSuccess("Cập nhật thông tin bàn thành công!");
      } else {
        await tableService.create(payload);
        setSuccess("Thêm bàn mới thành công!");
      }
      resetForm();
      await loadTables();
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu thông tin bàn."));
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (table) => {
    setError("");
    setSuccess("");
    setEditingId(table.id);
    setTableNumber(table.tableNumber ?? "");
    setName(table.name || "");
    setCapacity(table.capacity ?? "4");
    setStatus(table.status || "EMPTY");
    setLocation(table.location || "");
  };

  const handleQuickStatus = async (num, newStatus) => {
    setError("");
    setSuccess("");
    try {
      await tableService.updateStatus(num, newStatus);
      setSuccess(`Đã đổi trạng thái Bàn ${num} sang ${newStatus}!`);
      await loadTables();
    } catch (err) {
      setError(formatApiError(err, "Không thể đổi trạng thái bàn."));
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn chắc chắn muốn xóa bàn này?")) return;
    setError("");
    setSuccess("");
    try {
      await tableService.remove(id);
      setSuccess("Đã xóa bàn!");
      if (editingId === id) resetForm();
      await loadTables();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa bàn."));
    }
  };

  const filteredTables = tables.filter((t) =>
    statusFilter === "ALL" ? true : t.status === statusFilter
  );

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      {/* SƠ ĐỒ BÀN TRỰC QUAN */}
      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <div className="admin-card-head">
          <h2>🪑 Sơ đồ Bàn trực quan ({filteredTables.length})</h2>
          <div className="table-filter-pills">
            {["ALL", "EMPTY", "OCCUPIED", "RESERVED"].map((st) => (
              <button
                type="button"
                key={st}
                className={`filter-pill ${statusFilter === st ? "active" : ""}`}
                onClick={() => setStatusFilter(st)}
              >
                {st === "ALL"
                  ? "Tất cả"
                  : st === "EMPTY"
                  ? "Trống"
                  : st === "OCCUPIED"
                  ? "Đang dùng"
                  : "Đã đặt"}
              </button>
            ))}
          </div>
        </div>

        <div className="admin-tables-visual-grid">
          {filteredTables.map((t) => (
            <div
              key={t.id}
              className={`visual-table-card status-${t.status?.toLowerCase()}`}
            >
              <div className="visual-table-head">
                <strong>{t.name || `Bàn ${t.tableNumber}`}</strong>
                <span className="tile-status">{t.status}</span>
              </div>
              <div className="visual-table-meta">
                📍 {t.location || "Quán"} · 👥 {t.capacity} chỗ
              </div>
              <div className="visual-table-actions">
                <button
                  type="button"
                  className="btn-sm btn-edit"
                  onClick={() => handleQuickStatus(t.tableNumber, "EMPTY")}
                >
                  Trống
                </button>
                <button
                  type="button"
                  className="btn-sm btn-toggle"
                  onClick={() => handleQuickStatus(t.tableNumber, "OCCUPIED")}
                >
                  Có khách
                </button>
                <button
                  type="button"
                  className="btn-sm btn-reserved"
                  onClick={() => handleQuickStatus(t.tableNumber, "RESERVED")}
                >
                  Đặt trước
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* FORM THÊM / SỬA BÀN */}
      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h2>{editingId ? `Cập nhật bàn #${editingId}` : "Thêm bàn mới"}</h2>
        <form onSubmit={handleSubmit} className="admin-form-grid">
          <div className="form-field">
            <label>Số bàn *</label>
            <input
              type="number"
              placeholder="Ví dụ: 6"
              value={tableNumber}
              onChange={(e) => setTableNumber(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Tên bàn *</label>
            <input
              type="text"
              placeholder="Ví dụ: Bàn 6"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Số chỗ ngồi *</label>
            <input
              type="number"
              value={capacity}
              onChange={(e) => setCapacity(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Trạng thái</label>
            <select value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="EMPTY">EMPTY (Trống)</option>
              <option value="OCCUPIED">OCCUPIED (Đang có khách)</option>
              <option value="RESERVED">RESERVED (Đã đặt trước)</option>
            </select>
          </div>
          <div className="form-field">
            <label>Khu vực</label>
            <input
              type="text"
              placeholder="Ví dụ: Tầng 1, Sân vườn..."
              value={location}
              onChange={(e) => setLocation(e.target.value)}
            />
          </div>
          <div className="admin-form-actions">
            <button type="submit" className="btn-primary" disabled={loading}>
              {editingId ? "Lưu cập nhật" : "+ Thêm bàn"}
            </button>
            {editingId && (
              <button
                type="button"
                className="btn-secondary"
                onClick={resetForm}
              >
                Hủy
              </button>
            )}
          </div>
        </form>
      </div>

      {/* BẢNG QUẢN LÝ */}
      <div className="admin-card">
        <h2>Danh sách chi tiết ({tables.length} bàn)</h2>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Số bàn</th>
                <th>Tên bàn</th>
                <th>Sức chứa</th>
                <th>Khu vực</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {tables.map((t) => (
                <tr key={t.id}>
                  <td>
                    <strong>#{t.tableNumber}</strong>
                  </td>
                  <td>{t.name}</td>
                  <td>{t.capacity} chỗ</td>
                  <td>{t.location || "-"}</td>
                  <td>
                    <select
                      className="status-select"
                      value={t.status}
                      onChange={(e) =>
                        handleQuickStatus(t.tableNumber, e.target.value)
                      }
                    >
                      <option value="EMPTY">EMPTY</option>
                      <option value="OCCUPIED">OCCUPIED</option>
                      <option value="RESERVED">RESERVED</option>
                    </select>
                  </td>
                  <td className="action-cell">
                    <button
                      type="button"
                      className="btn-sm btn-edit"
                      onClick={() => handleEdit(t)}
                    >
                      ✏️ Sửa
                    </button>
                    <button
                      type="button"
                      className="btn-sm btn-del"
                      onClick={() => handleDelete(t.id)}
                    >
                      🗑 Xóa
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
