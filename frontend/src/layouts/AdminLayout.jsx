import { useEffect, useState } from "react";
import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import LoginPage from "../pages/client/LoginPage";
import { getCurrentUser, isAdminOrStaff, logoutMock } from "../services/authService";
import { inventoryService } from "../services/inventoryService";
import { menuService } from "../services/menuService";
import { shiftService } from "../services/operationsService";
import { paymentService } from "../services/paymentService";
import { tableService } from "../services/tableService";

const PAGE_TITLES = {
  "/admin": "📊 Tổng quan & Thống kê (Dashboard)",
  "/admin/pos": "☕ Bán Hàng & Gọi Món (POS)",
  "/admin/customer-hub": "👥 Khách hàng & Thành viên",
  "/admin/menu-hub": "📖 Quản trị thực đơn",
  "/admin/operations": "⚙️ Vận hành & Hệ thống",
  "/admin/categories": "📁 Danh mục món",
  "/admin/menu-items": "☕ Quản lý món",
  "/admin/tables": "🪑 Quản lý bàn",
  "/admin/orders": "📜 Lịch sử đơn hàng",
  "/admin/inventory": "📦 Kho nguyên liệu",
  "/admin/recipes": "🧪 Công thức pha chế",
  "/admin/payments": "💳 Thanh toán & Hoàn tiền",
  "/admin/reservations": "🗓️ Đặt bàn",
  "/admin/shifts": "🧾 Ca & đối soát",
  "/admin/suppliers": "🚚 Nhà cung cấp & chi phí",
  "/admin/promotions": "🎟️ Khuyến mãi",
  "/admin/customers": "👥 Khách hàng",
  "/admin/loyalty": "⭐ Điểm thưởng",
  "/admin/qr-orders": "📲 Gọi món QR",
};

const PARENT_HUB = {
  "/admin/customers": { path: "/admin/customer-hub", label: "Quay lại Khách hàng" },
  "/admin/loyalty": { path: "/admin/customer-hub", label: "Quay lại Khách hàng" },
  "/admin/menu-items": { path: "/admin/menu-hub", label: "Quay lại Quản trị thực đơn" },
  "/admin/categories": { path: "/admin/menu-hub", label: "Quay lại Quản trị thực đơn" },
  "/admin": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/orders": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/tables": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/inventory": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/recipes": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/reservations": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/shifts": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/suppliers": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/promotions": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/qr-orders": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
  "/admin/payments": { path: "/admin/operations", label: "Quay lại Vận hành & Hệ thống" },
};

const CUSTOMER_PATHS = ["/admin/customer-hub", "/admin/customers", "/admin/loyalty"];
const MENU_PATHS = ["/admin/menu-hub", "/admin/menu-items", "/admin/categories"];

export default function AdminLayout() {
  const location = useLocation();
  const navigate = useNavigate();
  const [clock, setClock] = useState(() => new Date().toLocaleTimeString("vi-VN"));
  const [currentUser, setCurrentUser] = useState(() => getCurrentUser());
  const [openShift, setOpenShift] = useState(null);
  const [authOpen, setAuthOpen] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  const [refreshing, setRefreshing] = useState(false);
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
    if (!isAdminOrStaff(getCurrentUser())) return;
    const [m, o, i, p, s] = await Promise.allSettled([
      menuService.getAll(),
      tableService.getAll(),
      inventoryService.getAll(),
      paymentService.getSummary(),
      shiftService.getCurrent(),
    ]);
    setServiceStatus({
      menu: m.status === "fulfilled",
      order: o.status === "fulfilled",
      inventory: i.status === "fulfilled",
      payment: p.status === "fulfilled",
    });
    if (s.status === "fulfilled" && s.value?.hasOpenShift) {
      setOpenShift(s.value.shift);
    } else {
      setOpenShift(null);
    }
  };

  useEffect(() => {
    if (isAdminOrStaff(currentUser)) {
      checkHealth();
    }
  }, [location.pathname, currentUser]);

  const handleRefreshAll = async () => {
    setRefreshing(true);
    setRefreshKey((prev) => prev + 1);
    await checkHealth();
    setTimeout(() => setRefreshing(false), 300);
  };

  const handleLogout = () => {
    logoutMock();
    navigate("/", { state: { openAuth: true } });
  };

  if (!currentUser) {
    return (
      <div className="chintyn-shell" style={{ justifyContent: "center", alignItems: "center", padding: "24px" }}>
        <div style={{ width: "100%", maxWidth: "430px" }}>
          <LoginPage />
          <div style={{ textAlign: "center", marginTop: "8px" }}>
            <Link to="/" className="detail-link">
              ← Quay lại Trang chủ Mộc Lam Coffee &amp; Tea
            </Link>
          </div>
        </div>
      </div>
    );
  }

  if (!isAdminOrStaff(currentUser)) {
    return (
      <div className="chintyn-shell" style={{ justifyContent: "center", alignItems: "center", padding: "24px" }}>
        <div className="chintyn-login-card" style={{ textAlign: "center" }}>
          <div style={{ fontSize: "2.4rem" }}>⛔</div>
          <h2 style={{ fontSize: "1.25rem", fontWeight: 800 }}>
            Không có quyền truy cập
          </h2>
          <p style={{ fontSize: "0.9rem", color: "#64748b" }}>
            Tài khoản khách hàng không thể vào khu vực Quản trị. Vui lòng đăng
            nhập bằng tài khoản Quản trị viên hoặc Thu ngân.
          </p>
          <div style={{ display: "flex", gap: "10px", justifyContent: "center", flexWrap: "wrap" }}>
            <Link to="/menu" className="btn-secondary">
              ← Về Thực đơn
            </Link>
            <button
              type="button"
              className="chintyn-login-submit"
              style={{ width: "auto", padding: "10px 18px", marginTop: 0 }}
              onClick={() => {
                logoutMock();
                setCurrentUser(null);
              }}
            >
              🔐 Đăng nhập tài khoản khác
            </button>
          </div>
        </div>
      </div>
    );
  }

  const title = PAGE_TITLES[location.pathname] || "☕ Mộc Lam Coffee & Tea · Quản trị";
  const trail = PARENT_HUB[location.pathname];

  const isPosActive = location.pathname === "/admin/pos";
  const isCustomerActive = CUSTOMER_PATHS.includes(location.pathname);
  const isMenuActive = MENU_PATHS.includes(location.pathname);
  const isOperationsActive = !isPosActive && !isCustomerActive && !isMenuActive;

  return (
    <div className="chintyn-shell">
      <div className="chintyn-identity">
        <div className="chintyn-identity-brand">
          <div className="chintyn-brand-icon">☕</div>
          <div className="chintyn-brand-text">
            <h2>MỘC LAM COFFEE</h2>
            <span>Hệ thống Quản lý &amp; Bán hàng</span>
          </div>
        </div>

        <div className="chintyn-identity-right">
          <Link to="/menu" className="chintyn-client-link">
            ← Trang khách hàng
          </Link>
          <button
            type="button"
            className="chintyn-user-pill"
            style={{ cursor: "pointer" }}
            onClick={() => setAuthOpen(true)}
            title="Tài khoản & Đăng nhập"
          >
            <span className="chintyn-user-avatar">{currentUser.avatar}</span>
            <span className="chintyn-user-meta">
              <span className="chintyn-user-name">{currentUser.fullName}</span>
              <span className="chintyn-user-role">{currentUser.role} · Đổi TK</span>
            </span>
          </button>
          <button
            type="button"
            className="btn-topbar-logout"
            onClick={handleLogout}
            title="Đăng xuất khỏi hệ thống"
          >
            <span>🚪</span>
            <span>Thoát</span>
          </button>
        </div>
      </div>

      <header className="chintyn-topbar">
        <div className="chintyn-topbar-left">
          <h1>{title}</h1>
          {(() => {
            const allOnline =
              serviceStatus.menu &&
              serviceStatus.order &&
              serviceStatus.inventory &&
              serviceStatus.payment;
            return (
              <span
                className={`svc-pill ${allOnline ? "online" : "offline"}`}
                title={
                  allOnline
                    ? "Hệ thống đang hoạt động ổn định"
                    : "Kết nối máy chủ đang bị gián đoạn"
                }
              >
                <span className="svc-dot" />{" "}
                {allOnline ? "Online" : "Mất kết nối"}
              </span>
            );
          })()}
        </div>

        <div className="admin-topbar-actions">
          <button
            type="button"
            className={`chintyn-quick-shift ${openShift ? "is-open" : ""}`}
            style={{ padding: "6px 12px", fontSize: "0.8rem" }}
            onClick={() => navigate("/admin/shifts")}
          >
            {openShift ? `🟢 Ca #${openShift.id} đang mở` : "⚪ Mở ca"}
          </button>
          <span className="realtime-clock">🕒 {clock}</span>
          <button
            type="button"
            className="btn-secondary btn-sm-pad"
            onClick={handleRefreshAll}
            disabled={refreshing}
            title="Tải lại toàn bộ dữ liệu trang hiện tại"
          >
            {refreshing ? "⏳ Đang làm mới..." : "🔄 Làm mới (F5)"}
          </button>
        </div>
      </header>

      {trail && (
        <div className="chintyn-section-trail">
          <button
            type="button"
            className="chintyn-back-btn"
            onClick={() => navigate(trail.path)}
          >
            ‹ {trail.label}
          </button>
          <span style={{ fontSize: "0.84rem", color: "#64748b", fontWeight: 600 }}>
            {title}
          </span>
        </div>
      )}

      <main className="chintyn-main">
        <Outlet key={refreshKey} />
      </main>

      {authOpen && <LoginPage isModal onClose={() => setAuthOpen(false)} />}

      <nav className="chintyn-bottom-nav" aria-label="Điều hướng chính ChinTyn">
        <button
          type="button"
          className={`chintyn-bottom-tab ${isPosActive ? "active" : ""}`}
          onClick={() => navigate("/admin/pos")}
        >
          <span className="chintyn-bottom-tab-icon">🪑</span>
          <span>Bán hàng</span>
        </button>

        <button
          type="button"
          className={`chintyn-bottom-tab ${isCustomerActive ? "active" : ""}`}
          onClick={() => navigate("/admin/customer-hub")}
        >
          <span className="chintyn-bottom-tab-icon">👥</span>
          <span>Khách hàng</span>
        </button>

        <button
          type="button"
          className={`chintyn-bottom-tab ${isMenuActive ? "active" : ""}`}
          onClick={() => navigate("/admin/menu-hub")}
        >
          <span className="chintyn-bottom-tab-icon">📖</span>
          <span>Quản trị thực đơn</span>
        </button>

        <button
          type="button"
          className={`chintyn-bottom-tab ${isOperationsActive ? "active" : ""}`}
          onClick={() => navigate("/admin/operations")}
        >
          <span className="chintyn-bottom-tab-icon">⚙️</span>
          <span>Vận hành &amp; Hệ thống</span>
        </button>
      </nav>
    </div>
  );
}
