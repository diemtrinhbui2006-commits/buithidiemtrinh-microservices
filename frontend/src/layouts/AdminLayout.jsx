import { Link, NavLink, Outlet } from "react-router-dom";

export default function AdminLayout() {
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">☕ Admin Quán Nước</div>
        <nav className="admin-nav">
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
            to="/admin/categories"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            📂 Quản lý Danh mục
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
            to="/admin/tables"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🪑 Quản lý Bàn
          </NavLink>
          <NavLink
            to="/admin/orders"
            className={({ isActive }) =>
              isActive ? "admin-link active" : "admin-link"
            }
          >
            🧾 Quản lý Phiếu gọi món
          </NavLink>
          <hr className="admin-divider" />
          <Link to="/menu" className="admin-link">
            ← Trang gọi món (Client)
          </Link>
        </nav>
      </aside>
      <main className="admin-main">
        <Outlet />
      </main>
    </div>
  );
}
