import { useEffect, useRef, useState } from "react";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { formatApiError } from "../../utils/errorHelper";
import { computeSizePrice, isToppingCategory } from "../../utils/sizePricing";

const PAGE_SIZE = 7;

export default function MenuManagePage() {
  const fileInputRef = useRef(null);
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [editingId, setEditingId] = useState(null);

  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [description, setDescription] = useState("");
  const [imageUrl, setImageUrl] = useState("");
  const [uploadingImage, setUploadingImage] = useState(false);
  const [stockQuantity, setStockQuantity] = useState("50");
  const [isAvailable, setIsAvailable] = useState(true);

  const [searchKeyword, setSearchKeyword] = useState("");
  const [currentPage, setCurrentPage] = useState(1);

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
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
    setStockQuantity("50");
    setIsAvailable(true);
    if (categories.length > 0) {
      setCategoryId(String(categories[0].id));
    }
  };

  const handleImageFileChange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setError("");
    setSuccess("");
    try {
      setUploadingImage(true);
      const data = await menuService.uploadImage(file);
      setImageUrl(data.imageUrl || "");
      setSuccess(`Đã tải ảnh "${file.name}" lên thành công!`);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải ảnh lên Menu Service."));
    } finally {
      setUploadingImage(false);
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
        stockQuantity: stockQuantity === "" ? 50 : Number(stockQuantity),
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
    setStockQuantity(item.stockQuantity ?? "50");
    setIsAvailable(item.isAvailable !== false);
  };

  const handleToggleAvailable = async (item) => {
    setError("");
    setSuccess("");
    try {
      const nextStatus = item.isAvailable === false;
      await menuService.update(item.id, {
        name: item.name,
        description: item.description,
        price: Number(item.price),
        isAvailable: nextStatus,
        imageUrl: item.imageUrl,
        categoryId: item.categoryId,
        stockQuantity: item.stockQuantity ?? 50,
      });
      setSuccess(
        `Đã chuyển "${item.name}" sang trạng thái ${nextStatus ? "Đang bán" : "Ngừng bán"}!`
      );
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể đổi trạng thái món."));
    }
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

  const kw = searchKeyword.trim().toLowerCase();
  const filteredItems = items.filter((item) => {
    if (!kw) return true;
    return (
      (item.name || "").toLowerCase().includes(kw) ||
      (item.categoryName || "").toLowerCase().includes(kw)
    );
  });

  const totalPages = Math.max(1, Math.ceil(filteredItems.length / PAGE_SIZE));
  const safePage = Math.min(currentPage, totalPages);
  const pageItems = filteredItems.slice(
    (safePage - 1) * PAGE_SIZE,
    safePage * PAGE_SIZE
  );

  return (
    <div>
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
            <label>Đơn giá chuẩn Size L (VNĐ) *</label>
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
            <label>Số lượng tồn (phần)</label>
            <input
              type="number"
              min="0"
              placeholder="50"
              value={stockQuantity}
              onChange={(e) => setStockQuantity(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>Hình ảnh món (Chọn từ máy tính)</label>
            <div className="upload-image-box">
              <input
                ref={fileInputRef}
                type="file"
                accept="image/png,image/jpeg,image/webp,image/gif"
                onChange={handleImageFileChange}
                style={{ display: "none" }}
              />
              <button
                type="button"
                className="btn-secondary btn-sm-pad"
                disabled={uploadingImage}
                onClick={() => fileInputRef.current?.click()}
              >
                {uploadingImage ? "⏳ Đang tải ảnh..." : "📁 Chọn ảnh từ thư mục"}
              </button>
              {imageUrl && (
                <div className="upload-preview-wrap">
                  <img
                    src={imageUrl}
                    alt="Preview"
                    className="upload-preview-thumb"
                    onError={(e) => {
                      e.currentTarget.style.display = "none";
                    }}
                  />
                  <button
                    type="button"
                    className="btn-sm btn-del"
                    onClick={() => {
                      setImageUrl("");
                      if (fileInputRef.current) fileInputRef.current.value = "";
                    }}
                  >
                    ✕ Xóa ảnh
                  </button>
                </div>
              )}
            </div>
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
        <div className="admin-card-head">
          <h2>Danh sách món nước ({filteredItems.length})</h2>
          <input
            type="text"
            className="admin-search-input"
            placeholder="🔍 Tìm theo tên món hoặc danh mục..."
            value={searchKeyword}
            onChange={(e) => {
              setSearchKeyword(e.target.value);
              setCurrentPage(1);
            }}
          />
        </div>

        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Ảnh</th>
                <th>Tên món</th>
                <th>Danh mục</th>
                <th>Đơn giá</th>
                <th>Tồn kho</th>
                <th>Lượt gọi</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {pageItems.length === 0 ? (
                <tr>
                  <td colSpan="9" style={{ textAlign: "center" }}>
                    Không tìm thấy món nước nào
                  </td>
                </tr>
              ) : (
                pageItems.map((item) => {
                  const avail = item.isAvailable !== false;
                  const hasRealImage =
                    item.imageUrl && !item.imageUrl.includes("example.com");
                  return (
                    <tr key={item.id}>
                      <td>#{item.id}</td>
                      <td>
                        {hasRealImage ? (
                          <img
                            src={item.imageUrl}
                            alt={item.name}
                            className="menu-table-thumb"
                            onError={(e) => {
                              e.currentTarget.style.display = "none";
                            }}
                          />
                        ) : (
                          <span className="menu-table-placeholder">☕</span>
                        )}
                      </td>
                      <td>
                        <strong>{item.name}</strong>
                      </td>
                      <td>
                        <span className="category-chip">
                          {item.categoryName || `#${item.categoryId}`}
                        </span>
                      </td>
                      <td>
                        <strong style={{ color: "#d97706" }}>
                          {formatPrice(item.price)}
                        </strong>
                        <div style={{ fontSize: "0.75rem", color: "#64748b", marginTop: "2px" }}>
                          {isToppingCategory(item.categoryName)
                            ? "Topping đồng giá mọi size"
                            : `M: ${formatPrice(computeSizePrice(item.price, "M", item.categoryName))} · XL: ${formatPrice(computeSizePrice(item.price, "XL", item.categoryName))} · 2XL: ${formatPrice(computeSizePrice(item.price, "2XL", item.categoryName))}`}
                        </div>
                      </td>
                      <td>{item.stockQuantity ?? 50} phần</td>
                      <td>{item.orderCount ?? 0}</td>
                      <td>
                        <span
                          className={`status-tag ${avail ? "tag-ok" : "tag-out"}`}
                        >
                          {avail ? "Đang bán" : "Ngừng bán"}
                        </span>
                      </td>
                      <td className="action-cell">
                        <button
                          type="button"
                          className="btn-sm btn-edit"
                          onClick={() => handleEdit(item)}
                        >
                          ✏️ Sửa
                        </button>
                        <button
                          type="button"
                          className="btn-sm btn-toggle"
                          onClick={() => handleToggleAvailable(item)}
                        >
                          {avail ? "Ngừng bán" : "Bật bán"}
                        </button>
                        <button
                          type="button"
                          className="btn-sm btn-del"
                          onClick={() => handleDelete(item.id)}
                        >
                          🗑 Xóa
                        </button>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="pagination-bar">
            <button
              type="button"
              className="btn-secondary btn-sm-pad"
              disabled={safePage <= 1}
              onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
            >
              ‹ Trước
            </button>
            <span>
              Trang {safePage} / {totalPages}
            </span>
            <button
              type="button"
              className="btn-secondary btn-sm-pad"
              disabled={safePage >= totalPages}
              onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
            >
              Sau ›
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
