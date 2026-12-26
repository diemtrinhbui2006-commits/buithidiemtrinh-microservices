import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { shiftService } from "../../services/operationsService";

const HUB_CONFIGS = {
  customer: {
    title: "Khách hàng",
    subtitle: "Chăm sóc khách hàng và chương trình thành viên",
    tiles: [
      {
        icon: "👥",
        title: "Khách hàng",
        desc: "Tra cứu hội viên, SĐT và hạng thành viên",
        to: "/admin/customers",
      },
      {
        icon: "⭐",
        title: "Điểm thưởng",
        desc: "Tích điểm hóa đơn và đổi quà ưu đãi",
        to: "/admin/loyalty",
      },
    ],
  },
  menu: {
    title: "Quản trị thực đơn",
    subtitle: "Cập nhật món và sắp xếp danh mục thực đơn",
    tiles: [
      {
        icon: "☕",
        title: "Quản lý món",
        desc: "Thêm/sửa món, upload ảnh từ máy, bật/tắt bán",
        to: "/admin/menu-items",
      },
      {
        icon: "📁",
        title: "Danh mục món",
        desc: "Phân loại Cà phê, Trà sữa, Trà trái cây, Topping",
        to: "/admin/categories",
      },
    ],
  },
  operations: {
    title: "Vận hành & Hệ thống",
    subtitle: "Các công cụ quản lý quán trong một nơi",
    tiles: [
      {
        icon: "📜",
        title: "Lịch sử đơn hàng",
        to: "/admin/orders",
      },
      {
        icon: "🪑",
        title: "Quản lý bàn",
        to: "/admin/tables",
      },
      {
        icon: "📦",
        title: "Kho nguyên liệu",
        to: "/admin/inventory",
      },
      {
        icon: "🧪",
        title: "Công thức pha chế",
        to: "/admin/recipes",
      },
      {
        icon: "🗓️",
        title: "Đặt bàn",
        to: "/admin/reservations",
      },
      {
        icon: "🧾",
        title: "Ca & đối soát",
        to: "/admin/shifts",
      },
      {
        icon: "🚚",
        title: "Nhà cung cấp & chi phí",
        to: "/admin/suppliers",
      },
      {
        icon: "🎟️",
        title: "Khuyến mãi",
        to: "/admin/promotions",
      },
      {
        icon: "📲",
        title: "Gọi món QR",
        to: "/admin/qr-orders",
      },
      {
        icon: "📊",
        title: "Tổng quan (Dashboard)",
        to: "/admin",
      },
      {
        icon: "💳",
        title: "Thanh toán & Hoàn tiền",
        to: "/admin/payments",
      },
    ],
  },
};

export default function AdminHubPage({ hubKey }) {
  const navigate = useNavigate();
  const [openShift, setOpenShift] = useState(null);
  const config = HUB_CONFIGS[hubKey] || HUB_CONFIGS.operations;

  useEffect(() => {
    if (hubKey !== "operations") return;
    shiftService
      .getCurrent()
      .then((res) => {
        setOpenShift(res?.hasOpenShift ? res.shift : null);
      })
      .catch(() => setOpenShift(null));
  }, [hubKey]);

  return (
    <div className="chintyn-hub">
      <div className="chintyn-hub-header">
        <div>
          <p className="chintyn-hub-eyebrow">MỘC LAM COFFEE &amp; TEA</p>
          <h2>{config.title}</h2>
          <p>{config.subtitle}</p>
        </div>
        {hubKey === "operations" && (
          <button
            type="button"
            className={`chintyn-quick-shift ${openShift ? "is-open" : ""}`}
            onClick={() => navigate("/admin/shifts")}
          >
            {openShift
              ? `🔴 Đang mở ca #${openShift.id} · Chốt ca`
              : "🟢 Chưa mở ca · Mở ca ngay"}
          </button>
        )}
      </div>

      <div className="chintyn-feature-grid">
        {config.tiles.map((tile) => (
          <button
            key={tile.to}
            type="button"
            className="chintyn-feature-tile"
            onClick={() => navigate(tile.to)}
          >
            <div className="chintyn-tile-icon">{tile.icon}</div>
            <div className="chintyn-tile-body">
              <div className="chintyn-tile-title">{tile.title}</div>
              {tile.desc && <div className="chintyn-tile-desc">{tile.desc}</div>}
            </div>
            <span className="chintyn-tile-arrow" aria-hidden="true">
              ›
            </span>
          </button>
        ))}
      </div>
    </div>
  );
}
