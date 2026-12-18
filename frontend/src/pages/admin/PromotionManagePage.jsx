import { useEffect, useState } from "react";
import { promotionService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function PromotionManagePage() {
  const [promos, setPromos] = useState([]);
  const [form, setForm] = useState({
    code: "",
    name: "",
    discountType: "PERCENT",
    discountValue: 10,
    minimumSpend: 50000,
    usageLimit: 100,
    active: true,
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  const loadPromos = async () => {
    try {
      setError("");
      const data = await promotionService.getAll();
      setPromos(data || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách khuyến mãi."));
    }
  };

  useEffect(() => {
    loadPromos();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      await promotionService.create({
        code: form.code.trim().toUpperCase(),
        name: form.name.trim(),
        discountType: form.discountType,
        discountValue: Number(form.discountValue),
        minimumSpend: Number(form.minimumSpend || 0),
        usageLimit: form.usageLimit ? Number(form.usageLimit) : null,
        active: form.active,
      });
      setSuccess("Đã tạo chương trình khuyến mãi mới!");
      setForm({
        code: "",
        name: "",
        discountType: "PERCENT",
        discountValue: 10,
        minimumSpend: 50000,
        usageLimit: 100,
        active: true,
      });
      await loadPromos();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo khuyến mãi."));
    }
  };

  const handleToggle = async (id) => {
    try {
      await promotionService.toggle(id);
      await loadPromos();
    } catch (err) {
      setError(formatApiError(err, "Không thể cập nhật trạng thái."));
    }
  };

  const handleDelete = async (id) => {
    try {
      await promotionService.remove(id);
      await loadPromos();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa khuyến mãi."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          <h3 className="card-heading">🎟️ Tạo Mã khuyến mãi mới</h3>
          <form onSubmit={handleSubmit} className="admin-form">
            <label>
              Mã Code (in hoa) *
              <input
                type="text"
                required
                value={form.code}
                onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })}
                placeholder="VD: CHINTYN20"
              />
            </label>
            <label>
              Tên chương trình *
              <input
                type="text"
                required
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="VD: Giảm 20% cuối tuần"
              />
            </label>
            <div className="form-row-2">
              <label>
                Hình thức giảm
                <select
                  value={form.discountType}
                  onChange={(e) => setForm({ ...form, discountType: e.target.value })}
                >
                  <option value="PERCENT">Phần trăm (%)</option>
                  <option value="AMOUNT">Số tiền cố định (VNĐ)</option>
                </select>
              </label>
              <label>
                Giá trị giảm *
                <input
                  type="number"
                  min="1"
                  required
                  value={form.discountValue}
                  onChange={(e) => setForm({ ...form, discountValue: e.target.value })}
                />
              </label>
            </div>
            <div className="form-row-2">
              <label>
                Đơn tối thiểu (VNĐ)
                <input
                  type="number"
                  min="0"
                  value={form.minimumSpend}
                  onChange={(e) => setForm({ ...form, minimumSpend: e.target.value })}
                />
              </label>
              <label>
                Giới hạn lượt dùng
                <input
                  type="number"
                  min="1"
                  value={form.usageLimit}
                  onChange={(e) => setForm({ ...form, usageLimit: e.target.value })}
                />
              </label>
            </div>
            <button type="submit" className="btn-primary">
              ➕ Tạo Khuyến mãi
            </button>
          </form>
        </section>

        <section className="card">
          <h3 className="card-heading">📋 Danh sách Mã khuyến mãi ({promos.length})</h3>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Mã &amp; Tên</th>
                  <th>Mức giảm</th>
                  <th>Lượt dùng</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {promos.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <strong>{p.code}</strong>
                      <div className="sub-text">{p.name}</div>
                    </td>
                    <td>
                      {p.discountType === "PERCENT"
                        ? `${p.discountValue}%`
                        : formatPrice(p.discountValue)}
                      <div className="sub-text">Tối thiểu: {formatPrice(p.minimumSpend)}</div>
                    </td>
                    <td>
                      {p.usageCount || 0} / {p.usageLimit ?? "∞"}
                    </td>
                    <td>
                      <span className={`status-pill ${p.active ? "completed" : "cancelled"}`}>
                        {p.active ? "ACTIVE" : "PAUSED"}
                      </span>
                    </td>
                    <td>
                      <div className="action-btn-group">
                        <button
                          type="button"
                          className="btn-secondary btn-xs"
                          onClick={() => handleToggle(p.id)}
                        >
                          {p.active ? "Khóa" : "Mở"}
                        </button>
                        <button
                          type="button"
                          className="btn-danger btn-xs"
                          onClick={() => handleDelete(p.id)}
                        >
                          Xóa
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  );
}
