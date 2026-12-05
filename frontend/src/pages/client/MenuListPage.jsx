import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import MenuItemCard from "../../components/MenuItemCard";
import OrderSlipCart from "../../components/OrderSlipCart";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { tableService } from "../../services/tableService";
import { orderService } from "../../services/orderService";

export default function MenuListPage({ selectedItems, setSelectedItems }) {
  const navigate = useNavigate();

  const [categories, setCategories] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [tables, setTables] = useState([]);
  const [activeCategory, setActiveCategory] = useState("ALL");
  const [fetching, setFetching] = useState(true);
  const [fetchError, setFetchError] = useState("");

  const [tableNumber, setTableNumber] = useState("1");
  const [customerName, setCustomerName] = useState("Diễm Trinh");
  const [customerPhone, setCustomerPhone] = useState("0901234567");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    async function loadInitialData() {
      try {
        setFetching(true);
        setFetchError("");
        const [catData, menuData, tableData] = await Promise.all([
          categoryService.getAll(),
          menuService.getAll(),
          tableService.getAll().catch(() => []),
        ]);
        setCategories(catData || []);
        setMenuItems(menuData || []);
        setTables(tableData || []);
      } catch (err) {
        setFetchError(
          err.response?.data?.message ||
            "Không thể tải dữ liệu từ Menu Service (8081) hoặc Order Service (8082). Vui lòng kiểm tra backend đã bật chưa!"
        );
      } finally {
        setFetching(false);
      }
    }
    loadInitialData();
  }, []);

  const categoryMap = categories.reduce((acc, cat) => {
    acc[cat.id] = cat.name;
    return acc;
  }, {});

  const filteredItems =
    activeCategory === "ALL"
      ? menuItems
      : menuItems.filter(
          (item) => Number(item.categoryId) === Number(activeCategory)
        );

  const handleAddToCart = (newItem) => {
    setSelectedItems((prev) => {
      const idx = prev.findIndex(
        (x) =>
          x.menuItemId === newItem.menuItemId &&
          x.size === newItem.size &&
          x.sugarLevel === newItem.sugarLevel &&
          x.iceLevel === newItem.iceLevel
      );
      if (idx >= 0) {
        const updated = [...prev];
        updated[idx] = {
          ...updated[idx],
          quantity: updated[idx].quantity + newItem.quantity,
        };
        return updated;
      }
      return [...prev, newItem];
    });
  };

  const handleUpdateQuantity = (index, newQty) => {
    setSelectedItems((prev) =>
      prev.map((item, idx) =>
        idx === index ? { ...item, quantity: Math.max(1, newQty) } : item
      )
    );
  };

  const handleUpdateNote = (index, note) => {
    setSelectedItems((prev) =>
      prev.map((item, idx) =>
        idx === index ? { ...item, toppingNotes: note } : item
      )
    );
  };

  const handleRemoveItem = (index) => {
    setSelectedItems((prev) => prev.filter((_, idx) => idx !== index));
  };

  async function handleCreateOrder() {
    if (selectedItems.length === 0) {
      alert("Vui lòng chọn ít nhất 1 món nước!");
      return;
    }

    const orderData = {
      tableNumber: tableNumber ? Number(tableNumber) : null,
      customerName: customerName.trim() || "Khách lẻ",
      customerPhone: customerPhone.trim() || null,
      orderType: tableNumber ? "DINE_IN" : "TAKE_AWAY",
      items: selectedItems.map((item) => ({
        menuItemId: item.menuItemId,
        quantity: Number(item.quantity),
        size: item.size,
        sugarLevel: item.sugarLevel,
        iceLevel: item.iceLevel,
        toppingNotes: item.toppingNotes || "",
      })),
    };

    try {
      setLoading(true);
      const result = await orderService.create(orderData);
      setSelectedItems([]);
      navigate("/order-success", { state: { order: result } });
    } catch (error) {
      alert(
        error.response?.data?.message ||
          error.response?.data?.error ||
          "Không thể tạo phiếu gọi món!"
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="menu-page-layout">
      <div className="menu-section">
        <div className="section-header">
          <h1>☕ Thực đơn Quán Nước</h1>
          <p>
            Chọn đồ uống yêu thích bên dưới để thêm vào phiếu gọi món (dữ liệu từ
            Menu Service :8081)
          </p>
        </div>

        <div className="category-tabs">
          <button
            type="button"
            className={`tab-btn ${activeCategory === "ALL" ? "active" : ""}`}
            onClick={() => setActiveCategory("ALL")}
          >
            Tất cả ({menuItems.length})
          </button>
          {categories.map((cat) => (
            <button
              type="button"
              key={cat.id}
              className={`tab-btn ${
                Number(activeCategory) === Number(cat.id) ? "active" : ""
              }`}
              onClick={() => setActiveCategory(cat.id)}
            >
              {cat.name}
            </button>
          ))}
        </div>

        {fetching && <div className="info-box">Đang tải thực đơn...</div>}
        {fetchError && <div className="error-box">⚠️ {fetchError}</div>}

        {!fetching && !fetchError && filteredItems.length === 0 && (
          <div className="info-box">Không có món nào trong danh mục này.</div>
        )}

        <div className="menu-grid">
          {filteredItems.map((item) => (
            <MenuItemCard
              key={item.id}
              item={item}
              categoryName={categoryMap[item.categoryId]}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>
      </div>

      <OrderSlipCart
        selectedItems={selectedItems}
        tables={tables}
        tableNumber={tableNumber}
        setTableNumber={setTableNumber}
        customerName={customerName}
        setCustomerName={setCustomerName}
        customerPhone={customerPhone}
        setCustomerPhone={setCustomerPhone}
        loading={loading}
        onUpdateQuantity={handleUpdateQuantity}
        onUpdateNote={handleUpdateNote}
        onRemoveItem={handleRemoveItem}
        onCreateOrder={handleCreateOrder}
      />
    </div>
  );
}
