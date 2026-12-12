import { useEffect, useState } from "react";
import { inventoryService } from "../../services/inventoryService";
import { formatApiError } from "../../utils/errorHelper";

const EMPTY_FORM = {
  code: "",
  name: "",
  unit: "g",
  currentStock: "",
  minThreshold: "",
  unitCost: "",
  active: true,
};

export default function InventoryManagePage() {
  const [ingredients, setIngredients] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);

  const [filterMode, setFilterMode] = useState("ALL");
  const [searchKeyword, setSearchKeyword] = useState("");
  const [movementQty, setMovementQty] = useState({});

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatMoney = (v) => Number(v || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setLoading(true);
      const [ingData, txData] = await Promise.all([
        inventoryService.getAll(),
        inventoryService.getTransactions(),
      ]);
      setIngredients(ingData || []);
      setTransactions(txData || []);
    } catch (err) {
      setError(
        formatApiError(err, "Không thể kết nối Inventory Service (Port 8083).")
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    if (!form.code.trim() || !form.name.trim() || !form.unit.trim()) {
      setError("Vui lòng nhập đầy đủ mã, tên và đơn vị tính của nguyên liệu!");
      return;
    }

    const payload = {
      code: form.code.trim().toUpperCase(),
      name: form.name.trim(),
      unit: form.unit.trim(),
      currentStock: Number(form.currentStock || 0),
      minThreshold: Number(form.minThreshold || 0),
      unitCost: Number(form.unitCost || 0),
      active: Boolean(form.active),
    };

    try {
      setSubmitting(true);
      if (editingId) {
        await inventoryService.update(editingId, payload);
        setSuccess("Cập nhật nguyên liệu thành công!");
      } else {
        await inventoryService.create(payload);
        setSuccess("Thêm nguyên liệu mới thành công!");
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu thông tin nguyên liệu."));
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (item) => {
    setEditingId(item.id);
    setForm({
      code: item.code || "",
      name: item.name || "",
      unit: item.unit || "g",
      currentStock: String(item.currentStock ?? ""),
      minThreshold: String(item.minThreshold ?? ""),
      unitCost: String(item.unitCost ?? ""),
      active: item.active !== false,
    });
    setError("");
    setSuccess("");
  };

  const handleMovement = async (item, type) => {
    const qty = Number(movementQty[item.id] || 100);
    if (!qty || qty <= 0) {
      setError("Số lượng nhập/xuất phải lớn hơn 0!");
      return;
    }
    setError("");
    setSuccess("");
    try {
      await inventoryService.adjustStock(item.id, {
        transactionType: type,
        quantity: qty,
        referenceCode: `${type === "IMPORT" ? "PN" : "PX"}-${Date.now() % 10000}`,
        note: type === "IMPORT" ? "Nhập kho nhanh từ Admin" : "Xuất kho nhanh từ Admin",
      });
      setSuccess(
        `Đã ${type === "IMPORT" ? "nhập" : "xuất"} ${qty} ${item.unit} [${item.name}]!`
      );
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể cập nhật tồn kho nguyên liệu."));
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn chắc chắn muốn xóa nguyên liệu này?")) return;
    setError("");
    setSuccess("");
    try {
      await inventoryService.remove(id);
      setSuccess("Đã xóa nguyên liệu!");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa nguyên liệu."));
    }
  };

  const handleCheckAlerts = async () => {
    setError("");
    setSuccess("");
    try {
      const alertRes = await inventoryService.triggerAlertCheck();
      setSuccess(`RabbitMQ Alert: ${alertRes.message}`);
    } catch (err) {
      setError(formatApiError(err, "Không thể kiểm tra cảnh báo kho."));
    }
  };

  const kw = searchKeyword.trim().toLowerCase();
  const filtered = ingredients.filter((it) => {
    const matchMode = filterMode === "ALL" || (filterMode === "LOW" && it.lowStock);
    const matchKw =
      !kw ||
      (it.name || "").toLowerCase().includes(kw) ||
      (it.code || "").toLowerCase().includes(kw);
    return matchMode && matchKw;
  });

  const lowCount = ingredients.filter((i) => i.lowStock).length;

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      <div className="stats-grid" style={{ marginBottom: "18px" }}>
        <div className="stat-card">
          <div className="stat-label">📦 Tổng nguyên liệu</div>
          <div className="stat-value">{ingredients.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">⚠️ Nguyên liệu sắp hết</div>
          <div
            className="stat-value"
            style={{ color: lowCount > 0 ? "#dc2626" : "#16a34a" }}
          >
            {lowCount}
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-label">🧾 Giao dịch kho gần đây</div>
          <div className="stat-value">{transactions.length}</div>
        </div>
      </div>

      <div className="admin-card">
        <div className="admin-card-head">
          <h2>{editingId ? "✏️ Cập nhật Nguyên liệu" : "➕ Thêm Nguyên liệu mới"}</h2>
          <button
            type="button"
            className="btn-secondary btn-sm-pad"
            onClick={handleCheckAlerts}
          >
            🔔 Quét cảnh báo RabbitMQ
          </button>
        </div>

        <form className="admin-form-grid" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Mã nguyên liệu *</label>
            <input
              type="text"
              placeholder="VD: ING-MATCHA"
              value={form.code}
              onChange={(e) => setForm({ ...form, code: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Tên nguyên liệu *</label>
            <input
              type="text"
              placeholder="VD: Bột Matcha Uji"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Đơn vị tính *</label>
            <input
              type="text"
              placeholder="g, ml, ly, gói..."
              value={form.unit}
              onChange={(e) => setForm({ ...form, unit: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Tồn kho hiện tại *</label>
            <input
              type="number"
              min="0"
              step="0.01"
              value={form.currentStock}
              onChange={(e) => setForm({ ...form, currentStock: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Ngưỡng tối thiểu *</label>
            <input
              type="number"
              min="0"
              step="0.01"
              value={form.minThreshold}
              onChange={(e) => setForm({ ...form, minThreshold: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Đơn giá nhập (đ)</label>
            <input
              type="number"
              min="0"
              value={form.unitCost}
              onChange={(e) => setForm({ ...form, unitCost: e.target.value })}
              required
            />
          </div>

          <div className="admin-form-actions">
            <button type="submit" className="btn-primary" disabled={submitting}>
              {submitting ? "Đang lưu..." : editingId ? "Lưu thay đổi" : "Thêm mới"}
            </button>
            {editingId && (
              <button
                type="button"
                className="btn-secondary"
                onClick={() => {
                  setEditingId(null);
                  setForm(EMPTY_FORM);
                }}
              >
                Hủy
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="admin-card">
        <div className="admin-card-head" style={{ flexWrap: "wrap", gap: "10px" }}>
          <h2>📋 Kho Nguyên liệu ({filtered.length})</h2>
          <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
            <input
              type="text"
              className="admin-search-input"
              placeholder="🔍 Tìm theo mã hoặc tên..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
            />
            <div className="table-filter-pills">
              <button
                type="button"
                className={`filter-pill ${filterMode === "ALL" ? "active" : ""}`}
                onClick={() => setFilterMode("ALL")}
              >
                Tất cả
              </button>
              <button
                type="button"
                className={`filter-pill ${filterMode === "LOW" ? "active" : ""}`}
                onClick={() => setFilterMode("LOW")}
              >
                ⚠️ Sắp hết ({lowCount})
              </button>
            </div>
          </div>
        </div>

        {loading ? (
          <div className="info-box">Đang tải dữ liệu kho nguyên liệu...</div>
        ) : (
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Mã</th>
                  <th>Nguyên liệu</th>
                  <th>Tồn kho</th>
                  <th>Ngưỡng</th>
                  <th>Giá nhập</th>
                  <th>Nhập / Xuất nhanh</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan="7" style={{ textAlign: "center" }}>
                      Không có nguyên liệu nào phù hợp
                    </td>
                  </tr>
                ) : (
                  filtered.map((item) => (
                    <tr key={item.id}>
                      <td>
                        <strong>{item.code}</strong>
                      </td>
                      <td>
                        <div>{item.name}</div>
                        {item.lowStock && (
                          <span className="status-tag tag-off">⚠️ Sắp hết</span>
                        )}
                      </td>
                      <td>
                        <strong>
                          {item.currentStock} {item.unit}
                        </strong>
                      </td>
                      <td>
                        {item.minThreshold} {item.unit}
                      </td>
                      <td>{formatMoney(item.unitCost)}</td>
                      <td>
                        <div className="action-cell" style={{ alignItems: "center" }}>
                          <input
                            type="number"
                            min="1"
                            style={{ width: "74px", padding: "4px 6px" }}
                            value={movementQty[item.id] ?? 100}
                            onChange={(e) =>
                              setMovementQty({
                                ...movementQty,
                                [item.id]: e.target.value,
                              })
                            }
                          />
                          <button
                            type="button"
                            className="btn-sm btn-edit"
                            onClick={() => handleMovement(item, "IMPORT")}
                          >
                            +Nhập
                          </button>
                          <button
                            type="button"
                            className="btn-sm btn-toggle"
                            onClick={() => handleMovement(item, "EXPORT")}
                          >
                            -Xuất
                          </button>
                        </div>
                      </td>
                      <td className="action-cell">
                        <button
                          type="button"
                          className="btn-sm btn-edit"
                          onClick={() => handleEdit(item)}
                        >
                          Sửa
                        </button>
                        <button
                          type="button"
                          className="btn-sm btn-del"
                          onClick={() => handleDelete(item.id)}
                        >
                          Xóa
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="admin-card">
        <h2>📜 Lịch sử Nhập / Xuất / Trừ kho tự động (RabbitMQ)</h2>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Thời gian</th>
                <th>Nguyên liệu</th>
                <th>Loại</th>
                <th>Số lượng</th>
                <th>Mã tham chiếu</th>
                <th>Ghi chú</th>
              </tr>
            </thead>
            <tbody>
              {transactions.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: "center" }}>
                    Chưa có giao dịch kho nào
                  </td>
                </tr>
              ) : (
                transactions.slice(0, 15).map((tx) => (
                  <tr key={tx.id}>
                    <td>
                      {tx.createdAt
                        ? new Date(tx.createdAt).toLocaleString("vi-VN")
                        : "-"}
                    </td>
                    <td>
                      <strong>{tx.ingredientName}</strong> ({tx.ingredientCode})
                    </td>
                    <td>
                      <span
                        className={`status-tag ${
                          tx.transactionType === "IMPORT" ? "tag-ok" : "tag-off"
                        }`}
                      >
                        {tx.transactionType}
                      </span>
                    </td>
                    <td>{tx.quantity}</td>
                    <td>{tx.referenceCode || "-"}</td>
                    <td>{tx.note || "-"}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
