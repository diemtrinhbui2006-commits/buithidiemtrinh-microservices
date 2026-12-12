import { useEffect, useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router-dom";
import { getCurrentUser } from "../services/authService";
import { inventoryService } from "../services/inventoryService";
import { menuService } from "../services/menuService";
import { paymentService } from "../services/paymentService";
import { tableService } from "../services/tableService";

const PAGE_TITLES = {
  "/admin": "📊 Tổng quan & Thống kê (Dashboard)",
  "/admin/pos": "🖥️ Bán hàng & Gọi món tại quầy (POS)",
  "/admin/categories": "📂 Quản lý Danh mục Đồ uống",
  "/admin/menu-items": "🧋 Quản lý Thực đơn (Menu Items)",
  "/admin/tables": "🪑 Sơ đồ & Quản lý Bàn Phục vụ",
  "/admin/orders": "🧾 Lịch sử Phiếu gọi món & In Bill",
  "/admin/inventory": "📦 Quản lý Kho Nguyên liệu (Inventory)",
  "/admin/payments": "💳 Quản lý Thanh toán & Hoàn tiền",
};

export default function AdminLayout() {
  const location = useLocation();
  const [clock, setClock] = useState(new Date().toLocaleTimeString("vi-VN"));
  const [currentUser, setCurrentUser] = useState(getCurrentUser());
  const [serviceStatus, setServiceStatus] = useState({
    menu: true,
    order: true,
    inventory: true,
    payment: true,
  });

  useEffect(() => {
    const timer = setInterval(() => {
      setClock(new Date().toLocaleTimeString("vi-VN"));
    }, 1000);
    const onAuthChanged = () => setCurrentUser(getCurrentUser());
    window.addEventListener("mock-auth-changed", onAuthChanged);
    return () => {
      clearInterval(timer);
      window.removeEventListener("mock-auth-changed", onAuthChanged);
    };
  }, []);

  const checkHealth = async () => {
    const [m, o, i, p] = await Promise.allSettled([
      menuService.getAll(),
      tableService.getAll(),
      inventoryService.getAll(),
      paymentService.getSummary(),
    ]);
    setServiceStatus({
      menu: m.status === "fulfilled",
      order: o.status === "fulfilled",
      inventory: i.status === "fulfilled",
      payment: p.status === "fulfilled",
    });
  };

  useEffect(() => {
    checkHealth();
  }, [location.pathname]);

  const title = PAGE_TITLES[location.pathname] || "☕ Quản trị Quán Cafe / Trà Sữa";

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">
          <span className="admin-brand-icon">☕</span>
          <div>
            <div>TRINH&apos;S COFFEE</div>
            <small>4 Microservices · Lab 05</small>
          </div>
        </div>

        <Link to="/login" className="admin-profile-card" title="Đổi tài khoản giả lập">
          <div className="admin-avatar">{currentUser.avatar}</div>
          <div>
            <div className="admin-profile-name">{currentUser.fullName}</div>
            <span className="admin-role-badge">
              {currentUser.role} · Đổi TK ⇄
            </span>
          </div>
        </Link>

        <nav className="admin-nav">
          <NavLink
            to="/admin/pos"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🖥️ Bán hàng tại quầy (POS)
          </NavLink>
          <NavLink
            to="/admin"
            end
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            📊 Tổng quan (Dashboard)
          </NavLink>
          <NavLink
            to="/admin/tables"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🪑 Sơ đồ &amp; Quản lý Bàn
          </NavLink>
          <NavLink
            to="/admin/menu-items"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🧋 Quản lý Món nước
          </NavLink>
          <NavLink
            to="/admin/categories"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            📂 Quản lý Danh mục
          </NavLink>
          <NavLink
            to="/admin/orders"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🧾 Lịch sử Phiếu &amp; In Bill
          </NavLink>
          <NavLink
            to="/admin/inventory"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            📦 Kho Nguyên liệu
          </NavLink>
          <NavLink
            to="/admin/payments"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            💳 Thanh toán (Payment)
          </NavLink>
          <hr className="admin-divider" />
          <Link to="/menu" className="admin-link">
            ← Trang khách hàng (Client)
          </Link>
        </nav>
      </aside>

      <div className="admin-content-wrap">
        <header className="admin-topbar">
          <div className="admin-topbar-title">
            <h1>{title}</h1>
            <div className="service-pills">
              <span
                className={`svc-pill ${serviceStatus.menu ? "online" : "offline"}`}
              >
                <span className="svc-dot" /> Menu :8081
              </span>
              <span
                className={`svc-pill ${serviceStatus.order ? "online" : "offline"}`}
              >
                <span className="svc-dot" /> Order :8082
              </span>
              <span
                className={`svc-pill ${serviceStatus.inventory ? "online" : "offline"}`}
              >
                <span className="svc-dot" /> Inventory :8083
              </span>
              <span
                className={`svc-pill ${serviceStatus.payment ? "online" : "offline"}`}
              >
                <span className="svc-dot" /> Payment :8084
              </span>
            </div>
          </div>

          <div className="admin-topbar-actions">
            <span className="realtime-clock">🕒 {clock}</span>
            <button
              type="button"
              className="btn-secondary btn-sm-pad"
              onClick={() => window.location.reload()}
            >
              🔄 Làm mới
            </button>
          </div>
        </header>

        <main className="admin-main">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
