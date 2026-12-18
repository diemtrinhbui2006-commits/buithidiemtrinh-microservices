import { useEffect, useState } from "react";
import { categoryService } from "../../services/categoryService";
import { formatApiError } from "../../utils/errorHelper";

export default function CategoryManagePage() {
  const [categories, setCategories] = useState([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const loadCategories = async () => {
    try {
      const data = await categoryService.getAll();
      setCategories(data || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách danh mục."));
    }
  };

  useEffect(() => {
    loadCategories();
  }, []);

  const resetForm = () => {
    setEditingId(null);
    setName("");
    setDescription("");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setLoading(true);
      const payload = { name, description };
      if (editingId) {
        await categoryService.update(editingId, payload);
        setSuccess("Cập nhật danh mục thành công!");
      } else {
        await categoryService.create(payload);
        setSuccess("Thêm danh mục mới thành công!");
      }
      resetForm();
      await loadCategories();
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu danh mục."));
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (cat) => {
    setError("");
    setSuccess("");
    setEditingId(cat.id);
    setName(cat.name || "");
    setDescription(cat.description || "");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn chắc chắn muốn xóa danh mục này?")) return;
    setError("");
    setSuccess("");
    try {
      await categoryService.remove(id);
      setSuccess("Đã xóa danh mục!");
      if (editingId === id) resetForm();
      await loadCategories();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa danh mục."));
    }
  };

  return (
    <div>
      <h1 className="admin-page-title">📂 Quản lý Danh mục Đồ uống</h1>
      <p className="admin-page-sub">
        Thêm, chỉnh sửa và sắp xếp các nhóm đồ uống trên thực đơn quán.
      </p>

      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h2>{editingId ? `Cập nhật danh mục #${editingId}` : "Thêm danh mục mới"}</h2>
        <form onSubmit={handleSubmit} className="admin-form-grid">
          <div className="form-field">
            <label>Tên danh mục *</label>
            <input
              type="text"
              placeholder="Ví dụ: Cà phê, Trà sữa..."
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Mô tả</label>
            <input
              type="text"
              placeholder="Mô tả ngắn..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>
          <div className="admin-form-actions">
            <button type="submit" className="btn-primary" disabled={loading}>
              {editingId ? "Lưu cập nhật" : "+ Thêm danh mục"}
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

      <div className="admin-card">
        <h2>Danh sách danh mục ({categories.length})</h2>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên danh mục</th>
                <th>Mô tả</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {categories.map((cat) => (
                <tr key={cat.id}>
                  <td>#{cat.id}</td>
                  <td>
                    <strong>{cat.name}</strong>
                  </td>
                  <td>{cat.description || "-"}</td>
                  <td className="action-cell">
                    <button
                      type="button"
                      className="btn-sm btn-edit"
                      onClick={() => handleEdit(cat)}
                    >
                      Sửa
                    </button>
                    <button
                      type="button"
                      className="btn-sm btn-del"
                      onClick={() => handleDelete(cat.id)}
                    >
                      Xóa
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
