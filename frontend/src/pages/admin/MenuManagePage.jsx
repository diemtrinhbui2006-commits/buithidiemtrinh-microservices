import { useEffect, useState } from "react";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { formatApiError } from "../../utils/errorHelper";

export default function MenuManagePage() {
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [editingId, setEditingId] = useState(null);

  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [description, setDescription] = useState("");
  const [imageUrl, setImageUrl] = useState("");
  const [isAvailable, setIsAvailable] = useState(true);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      const [menuData, catData] = await Promise.all([
        menuService.getAll(),
        categoryService.getAll(),
      ]);
      setItems(menuData || []);
      setCategories(catData || []);
      if (!categoryId && catData && catData.length > 0) {
        setCategoryId(String(catData[0].id));
      }
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách món nước."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const resetForm = () => {
    setEditingId(null);
    setName("");
    setPrice("");
    setDescription("");
    setImageUrl("");
    setIsAvailable(true);
    if (categories.length > 0) {
      setCategoryId(String(categories[0].id));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setLoading(true);
      const payload = {
        name,
        description,
        price: price === "" ? null : Number(price),
        isAvailable,
        imageUrl,
        categoryId: categoryId === "" ? null : Number(categoryId),
      };

      if (editingId) {
        await menuService.update(editingId, payload);
        setSuccess("Cập nhật món nước thành công!");
      } else {
        await menuService.create(payload);
        setSuccess("Thêm món nước mới thành công!");
      }
      resetForm();
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu món nước."));
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (item) => {
    setError("");
    setSuccess("");
    setEditingId(item.id);
    setName(item.name || "");
    setPrice(item.price ?? "");
    setCategoryId(item.categoryId ? String(item.categoryId) : "");
    setDescription(item.description || "");
    setImageUrl(item.imageUrl || "");
    setIsAvailable(item.isAvailable !== false);
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Bạn chắc chắn muốn xóa món nước này?")) return;
    setError("");
    setSuccess("");
    try {
      await menuService.remove(id);
      setSuccess("Đã xóa món nước!");
      if (editingId === id) resetForm();
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa món nước."));
    }
  };

  return (
    <div>
      <h1 className="admin-page-title">🧋 Quản lý Thực đơn (Menu Items)</h1>
      <p className="admin-page-sub">
        CRUD bảng <code>menu_items</code> với DTO, Validation &amp; Exception
        Handling trên Menu Service (:8081).
      </p>

      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h2>{editingId ? `Cập nhật món #${editingId}` : "Thêm món nước mới"}</h2>
        <form onSubmit={handleSubmit} className="admin-form-grid">
          <div className="form-field">
            <label>Tên món nước *</label>
            <input
              type="text"
              placeholder="Ví dụ: Trà sữa Matcha"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Đơn giá (VNĐ) *</label>
            <input
              type="number"
              placeholder="Ví dụ: 35000"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Danh mục *</label>
            <select
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
            >
              <option value="">-- Chọn danh mục --</option>
              {categories.map((cat) => (
                <option key={cat.id} value={cat.id}>
                  {cat.name}
                </option>
              ))}
            </select>
          </div>
          <div className="form-field">
            <label>Mô tả</label>
            <input
              type="text"
              placeholder="Mô tả hương vị..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>URL hình ảnh</label>
            <input
              type="text"
              placeholder="https://example.com/image.jpg"
              value={imageUrl}
              onChange={(e) => setImageUrl(e.target.value)}
            />
          </div>
          <div className="form-field checkbox-field">
            <label>
              <input
                type="checkbox"
                checked={isAvailable}
                onChange={(e) => setIsAvailable(e.target.checked)}
              />{" "}
              Đang còn hàng (Cho phép gọi món)
            </label>
          </div>
          <div className="admin-form-actions">
            <button type="submit" className="btn-primary" disabled={loading}>
              {editingId ? "Lưu cập nhật" : "+ Thêm món"}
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
        <h2>Danh sách món nước ({items.length})</h2>
        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên món</th>
                <th>Danh mục</th>
                <th>Đơn giá</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td>#{item.id}</td>
                  <td>
                    <strong>{item.name}</strong>
                  </td>
                  <td>{item.categoryName || `#${item.categoryId}`}</td>
                  <td>{formatPrice(item.price)}</td>
                  <td>
                    <span
                      className={`status-tag ${
                        item.isAvailable !== false ? "tag-ok" : "tag-out"
                      }`}
                    >
                      {item.isAvailable !== false ? "Còn món" : "Hết hàng"}
                    </span>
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
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
