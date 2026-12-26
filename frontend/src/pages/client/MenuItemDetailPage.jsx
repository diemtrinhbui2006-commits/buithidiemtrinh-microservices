import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { menuService } from "../../services/menuService";
import { formatApiError } from "../../utils/errorHelper";
import { computeSizePrice, getSizePriceTable, isToppingCategory } from "../../utils/sizePricing";

export default function MenuItemDetailPage({ setSelectedItems }) {
  const { id } = useParams();
  const navigate = useNavigate();

  const [item, setItem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [quantity, setQuantity] = useState(1);
  const [size, setSize] = useState("L");
  const [sugarLevel, setSugarLevel] = useState("100%");
  const [iceLevel, setIceLevel] = useState("100%");
  const [toppingNotes, setToppingNotes] = useState("");

  useEffect(() => {
    async function loadDetail() {
      try {
        setLoading(true);
        setError("");
        const data = await menuService.getById(id);
        setItem(data);
      } catch (err) {
        setError(formatApiError(err, "Không tìm thấy món nước!"));
      } finally {
        setLoading(false);
      }
    }
    loadDetail();
  }, [id]);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const handleAddAndGoToMenu = () => {
    if (!item || item.isAvailable === false) return;
    const unitPrice = computeSizePrice(item.price, size, item.categoryName);
    setSelectedItems((prev) => [
      ...prev,
      {
        menuItemId: item.id,
        name: item.name,
        price: unitPrice,
        quantity: Math.max(1, Number(quantity) || 1),
        size,
        sugarLevel,
        iceLevel,
        toppingNotes,
      },
    ]);
    navigate("/menu");
  };

  if (loading) {
    return <div className="info-box">Đang tải thông tin chi tiết món...</div>;
  }

  if (error || !item) {
    return (
      <div className="detail-card">
        <div className="error-box">⚠️ {error || "Không tìm thấy món nước"}</div>
        <Link to="/menu" className="btn-secondary">
          ← Quay lại thực đơn
        </Link>
      </div>
    );
  }

  const isAvailable = item.isAvailable !== false;

  const currentPrice = computeSizePrice(item.price, size, item.categoryName);
  const toppingItem = isToppingCategory(item.categoryName);
  const sizeTable = getSizePriceTable(item.price, item.categoryName);

  return (
    <div className="detail-card">
      <div className="detail-breadcrumb">
        <Link to="/menu">← Quay lại thực đơn</Link>
      </div>

      <div className="detail-header">
        <div>
          <span className="category-chip">
            {item.categoryName || `Danh mục #${item.categoryId || "-"}`}
          </span>
          <h1>{item.name}</h1>
        </div>
        <span className={`status-tag ${isAvailable ? "tag-ok" : "tag-out"}`}>
          {isAvailable ? "Còn phục vụ" : "Tạm hết hàng"}
        </span>
      </div>

      <p className="detail-desc">
        {item.description || "Món nước pha chế tươi mới mỗi ngày."}
      </p>

      {item.imageUrl && !item.imageUrl.includes("example.com") && (
        <img
          src={item.imageUrl}
          alt={item.name}
          className="detail-hero-img"
          onError={(e) => {
            e.currentTarget.style.display = "none";
          }}
        />
      )}

      <div className="detail-price">{formatPrice(currentPrice)}</div>
      <div style={{ display: "flex", flexWrap: "wrap", gap: "8px", marginBottom: "10px" }}>
        {toppingItem ? (
          <span className="category-chip">Topping đồng giá mọi size ly: {formatPrice(item.price)}</span>
        ) : (
          sizeTable.map((row) => (
            <span
              key={row.code}
              style={{
                fontSize: "0.82rem",
                padding: "4px 10px",
                borderRadius: "999px",
                border: size === row.code ? "1px solid #2563eb" : "1px solid #e2e8f0",
                background: size === row.code ? "#eff6ff" : "#f8fafc",
                color: size === row.code ? "#1d4ed8" : "#475569",
                fontWeight: size === row.code ? 700 : 500,
              }}
            >
              {row.code}: {formatPrice(row.price)}
            </span>
          ))
        )}
      </div>
      <div style={{ marginBottom: "14px", fontSize: "0.9rem", color: "#475569" }}>
        Số lượng còn lại hôm nay: <strong>{item.stockQuantity ?? 50} phần</strong> · Tổng lượt đã gọi:{" "}
        <strong>{item.orderCount ?? 0}</strong>
      </div>

      <div className="detail-form-grid">
        <div className="form-field">
          <label>Kích cỡ (Size)</label>
          <select value={size} onChange={(e) => setSize(e.target.value)}>
            <option value="M">Size M (500ml · {formatPrice(computeSizePrice(item.price, "M", item.categoryName))})</option>
            <option value="L">Size L (700ml · {formatPrice(computeSizePrice(item.price, "L", item.categoryName))})</option>
            <option value="XL">Size XL (1000ml · {formatPrice(computeSizePrice(item.price, "XL", item.categoryName))})</option>
            <option value="2XL">Size 2XL (1300ml · {formatPrice(computeSizePrice(item.price, "2XL", item.categoryName))})</option>
          </select>
        </div>

        <div className="form-field">
          <label>Mức đường</label>
          <select
            value={sugarLevel}
            onChange={(e) => setSugarLevel(e.target.value)}
          >
            <option value="0%">0% (Không đường)</option>
            <option value="30%">30% (Ít ngọt)</option>
            <option value="50%">50% (Nửa đường)</option>
            <option value="70%">70% (Vừa)</option>
            <option value="100%">100% (Tiêu chuẩn)</option>
          </select>
        </div>

        <div className="form-field">
          <label>Mức đá</label>
          <select
            value={iceLevel}
            onChange={(e) => setIceLevel(e.target.value)}
          >
            <option value="0%">0% (Không đá)</option>
            <option value="50%">50% (Ít đá)</option>
            <option value="100%">100% (Bình thường)</option>
          </select>
        </div>

        <div className="form-field">
          <label>Số lượng</label>
          <input
            type="number"
            min="1"
            value={quantity}
            onChange={(e) => setQuantity(Math.max(1, Number(e.target.value)))}
          />
        </div>
      </div>

      <div className="form-field" style={{ marginBottom: "16px" }}>
        <label>Ghi chú / Topping thêm</label>
        <input
          type="text"
          placeholder="Ví dụ: Thêm trân châu đen, ít ngọt..."
          value={toppingNotes}
          onChange={(e) => setToppingNotes(e.target.value)}
        />
      </div>

      <div className="hero-actions" style={{ justifyContent: "flex-start" }}>
        <button
          type="button"
          className="btn-primary"
          onClick={handleAddAndGoToMenu}
          disabled={!isAvailable}
          style={{ flex: "0 0 auto", padding: "10px 22px" }}
        >
          + Thêm vào phiếu gọi món
        </button>
        <Link to="/menu" className="btn-secondary">
          Xem món khác
        </Link>
      </div>
    </div>
  );
}
