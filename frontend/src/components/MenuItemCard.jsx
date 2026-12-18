import { useState } from "react";
import { Link } from "react-router-dom";

export default function MenuItemCard({ item, categoryName, onAddToCart }) {
  const [quantity, setQuantity] = useState(1);
  const [size, setSize] = useState("M");
  const [sugarLevel, setSugarLevel] = useState("100%");
  const [iceLevel, setIceLevel] = useState("100%");

  const isAvailable = item.isAvailable !== false;

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const handleAdd = () => {
    if (!isAvailable) return;
    const validQty = Math.max(1, Number(quantity) || 1);
    onAddToCart({
      menuItemId: item.id,
      name: item.name,
      price: item.price,
      quantity: validQty,
      size,
      sugarLevel,
      iceLevel,
      toppingNotes: "",
    });
    setQuantity(1);
  };

  return (
    <div className={`menu-card ${!isAvailable ? "menu-card-disabled" : ""}`}>
      <div className="menu-card-top">
        <span className="category-chip">
          {item.categoryName || categoryName || "Đồ uống"}
        </span>
        <span
          className={`status-tag ${isAvailable ? "tag-ok" : "tag-out"}`}
        >
          {isAvailable ? "Còn món" : "Hết hàng"}
        </span>
      </div>

      {item.imageUrl && !item.imageUrl.includes("example.com") && (
        <img
          src={item.imageUrl}
          alt={item.name}
          className="menu-card-img"
          onError={(e) => {
            e.currentTarget.style.display = "none";
          }}
        />
      )}

      <h3 className="menu-card-title">
        <Link to={`/menu/${item.id}`} className="menu-link-title">
          {item.name}
        </Link>
      </h3>
      <p className="menu-card-desc">
        {item.description || "Hương vị pha chế đặc biệt mỗi ngày."}
      </p>

      <div className="menu-card-price-row">
        <span className="menu-card-price">{formatPrice(item.price)}</span>
        <span style={{ fontSize: "0.78rem", color: "#64748b" }}>
          Còn {item.stockQuantity ?? 50} · Đã gọi {item.orderCount ?? 0}
        </span>
        <Link to={`/menu/${item.id}`} className="detail-link">
          Chi tiết →
        </Link>
      </div>

      <div className="drink-options">
        <label>
          Size
          <select value={size} onChange={(e) => setSize(e.target.value)}>
            <option value="S">S</option>
            <option value="M">M</option>
            <option value="L">L</option>
          </select>
        </label>
        <label>
          Đường
          <select
            value={sugarLevel}
            onChange={(e) => setSugarLevel(e.target.value)}
          >
            <option value="0%">0%</option>
            <option value="50%">50%</option>
            <option value="70%">70%</option>
            <option value="100%">100%</option>
          </select>
        </label>
        <label>
          Đá
          <select
            value={iceLevel}
            onChange={(e) => setIceLevel(e.target.value)}
          >
            <option value="0%">0%</option>
            <option value="50%">50%</option>
            <option value="100%">100%</option>
          </select>
        </label>
      </div>

      <div className="menu-card-actions">
        <div className="qty-field">
          <span>SL:</span>
          <input
            type="number"
            min="1"
            value={quantity}
            onChange={(e) => setQuantity(Math.max(1, Number(e.target.value)))}
            disabled={!isAvailable}
          />
        </div>
        <button
          type="button"
          className="btn-primary"
          onClick={handleAdd}
          disabled={!isAvailable}
        >
          + Thêm món
        </button>
      </div>
    </div>
  );
}
