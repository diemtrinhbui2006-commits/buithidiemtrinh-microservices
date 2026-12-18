import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { customerService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function CustomerManagePage() {
  const navigate = useNavigate();
  const [customers, setCustomers] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [form, setForm] = useState({ name: "", phone: "", email: "" });
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const loadCustomers = async (search = "") => {
    try {
      setError("");
      const data = await customerService.getAll(search);
      setCustomers(data || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách khách hàng."));
    }
  };

  useEffect(() => {
    loadCustomers();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      if (editingId) {
        await customerService.update(editingId, form);
        setSuccess("Đã cập nhật thông tin khách hàng!");
      } else {
        await customerService.create(form);
        setSuccess("Đã đăng ký khách hàng thành viên mới!");
      }
      setForm({ name: "", phone: "", email: "" });
      setEditingId(null);
      await loadCustomers(keyword);
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu thông tin khách hàng."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          <h3 className="card-heading">
            {editingId ? "✏️ Cập nhật Khách hàng" : "👤 Đăng ký Thành viên mới"}
          </h3>
          <form onSubmit={handleSubmit} className="admin-form">
            <label>
              Họ và tên *
              <input
                type="text"
                required
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="VD: Trần Minh Quân"
              />
            </label>
            <label>
              Số điện thoại *
              <input
                type="text"
                required
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                placeholder="090xxxxxxx"
              />
            </label>
            <label>
              Email
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="email@example.com"
              />
            </label>
            <div style={{ display: "flex", gap: "8px" }}>
              <button type="submit" className="btn-primary">
                {editingId ? "💾 Cập nhật" : "➕ Lưu Khách hàng"}
              </button>
              {editingId && (
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => {
                    setEditingId(null);
                    setForm({ name: "", phone: "", email: "" });
                  }}
                >
                  Hủy sửa
                </button>
              )}
            </div>
          </form>
        </section>

        <section className="card">
          <div className="card-header-flex">
            <h3 className="card-heading">📋 Danh bạ Khách hàng ({customers.length})</h3>
            <div style={{ display: "flex", gap: "8px" }}>
              <input
                type="text"
                placeholder="🔍 Tìm tên hoặc SĐT..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
                style={{ padding: "6px 10px", borderRadius: "8px", border: "1px solid #cbd5e1" }}
              />
              <button
                type="button"
                className="btn-secondary btn-sm-pad"
                onClick={() => loadCustomers(keyword)}
              >
                Tìm
              </button>
            </div>
          </div>

          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Khách hàng</th>
                  <th>Hạng</th>
                  <th>Điểm tích lũy</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {customers.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <strong>{c.name}</strong>
                      <div className="sub-text">{c.phone} {c.email ? `· ${c.email}` : ""}</div>
                    </td>
                    <td>
                      <span className="status-pill completed">{c.tier}</span>
                    </td>
                    <td>
                      <strong>{c.loyaltyPoints} điểm</strong>
                    </td>
                    <td>
                      <div className="action-btn-group">
                        <button
                          type="button"
                          className="btn-secondary btn-xs"
                          onClick={() => {
                            setEditingId(c.id);
                            setForm({ name: c.name, phone: c.phone, email: c.email || "" });
                          }}
                        >
                          Sửa
                        </button>
                        <button
                          type="button"
                          className="btn-primary btn-xs"
                          onClick={() => navigate("/admin/loyalty")}
                        >
                          Đổi điểm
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
