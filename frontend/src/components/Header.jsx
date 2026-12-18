import { useEffect, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { getCurrentUser, isAdminOrStaff, logoutMock } from "../services/authService";

export default function Header({ cartCount = 0 }) {
  const navigate = useNavigate();
  const [currentUser, setCurrentUser] = useState(() => getCurrentUser());

  useEffect(() => {
    const onAuthChanged = () => setCurrentUser(getCurrentUser());
    window.addEventListener("mock-auth-changed", onAuthChanged);
    return () => window.removeEventListener("mock-auth-changed", onAuthChanged);
  }, []);

  const canAccessAdmin = isAdminOrStaff(currentUser);
  const isClientLogged = currentUser && currentUser.role === "CLIENT";

  const handleAdminClick = (e) => {
    if (!canAccessAdmin) {
      e.preventDefault();
      window.dispatchEvent(new Event("open-auth-modal"));
    }
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand">
          <span className="brand-icon">☕</span>
          <span>Mộc Lam Coffee &amp; Tea</span>
        </Link>

        <nav className="nav-links">
          <NavLink
            to="/"
            end
            className={({ isActive }) =>
              isActive ? "nav-link active" : "nav-link"
            }
          >
            Trang chủ
          </NavLink>
          <NavLink
            to="/menu"
            className={({ isActive }) =>
              isActive ? "nav-link active" : "nav-link"
            }
          >
            Thực đơn &amp; Gọi món
          </NavLink>
          <NavLink
            to="/orders"
            className={({ isActive }) =>
              isActive ? "nav-link active" : "nav-link"
            }
          >
            Phiếu đã gọi
          </NavLink>
          {!isClientLogged && (
            <NavLink
              to="/admin"
              onClick={handleAdminClick}
              className={({ isActive }) =>
                isActive ? "nav-link active" : "nav-link"
              }
            >
              Quản trị
            </NavLink>
          )}
        </nav>

        <div className="navbar-right-actions">
          {currentUser ? (
            <>
              <button
                type="button"
                className="user-pill"
                onClick={() => window.dispatchEvent(new Event("open-auth-modal"))}
                title="Đổi tài khoản"
              >
                <span>
                  👤 {isClientLogged ? currentUser.fullName : "Tài khoản"}
                </span>
              </button>
              <button
                type="button"
                className="user-pill"
                onClick={() => {
                  logoutMock();
                  navigate("/");
                }}
                title="Đăng xuất"
              >
                <span>🚪 Thoát</span>
              </button>
            </>
          ) : (
            <button
              type="button"
              className="user-pill"
              onClick={() => window.dispatchEvent(new Event("open-auth-modal"))}
              title="Đăng nhập tài khoản"
            >
              <span>🔐 Đăng nhập</span>
            </button>
          )}
          <Link to="/menu" className="cart-pill" title="Số lượng ly đang chọn trong giỏ">
            <span>🛒 Món đang chọn</span>
            <span className="cart-badge">{cartCount}</span>
          </Link>
        </div>
      </div>
    </header>
  );
}
