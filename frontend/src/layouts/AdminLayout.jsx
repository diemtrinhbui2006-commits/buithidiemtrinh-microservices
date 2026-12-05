import { useEffect, useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router-dom";
import { menuService } from "../services/menuService";
import { tableService } from "../services/tableService";

const PAGE_TITLES = {
  "/admin": "📊 Tổng quan & Thống kê (Dashboard)",
  "/admin/pos": "🖥️ Bán hàng & Gọi món tại quầy (POS)",
  "/admin/categories": "📂 Quản lý Danh mục Đồ uống",
  "/admin/menu-items": "🧋 Quản lý Thực đơn (Menu Items)",
  "/admin/tables": "🪑 Sơ đồ & Quản lý Bàn Phục vụ",
  "/admin/orders": "🧾 Lịch sử Phiếu gọi món & In Bill",
};

export default function AdminLayout() {
  const location = useLocation();
  const [clock, setClock] = useState(new Date().toLocaleTimeString("vi-VN"));
  const [serviceStatus, setServiceStatus] = useState({
    menu: true,
    order: true,
  });

  useEffect(() => {
    const timer = setInterval(() => {
      setClock(new Date().toLocaleTimeString("vi-VN"));
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  const checkHealth = async () => {
    const [m, o] = await Promise.allSettled([
      menuService.getAll(),
      tableService.getAll(),
    ]);
    setServiceStatus({
      menu: m.status === "fulfilled",
      order: o.status === "fulfilled",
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
            <small>Quản lý Microservices</small>
          </div>
        </div>

        <div className="admin-profile-card">
          <div className="admin-avatar">DT</div>
          <div>
            <div className="admin-profile-name">Bùi Thị Diễm Trinh</div>
            <span className="admin-role-badge">ADMIN · CCQ2411D</span>
          </div>
        </div>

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
