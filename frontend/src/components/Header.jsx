import { useEffect, useState } from "react";
import { Link, NavLink } from "react-router-dom";
import { getCurrentUser } from "../services/authService";

export default function Header({ cartCount = 0 }) {
  const [currentUser, setCurrentUser] = useState(getCurrentUser());

  useEffect(() => {
    const onAuthChanged = () => setCurrentUser(getCurrentUser());
    window.addEventListener("mock-auth-changed", onAuthChanged);
    return () => window.removeEventListener("mock-auth-changed", onAuthChanged);
  }, []);

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand">
          <span className="brand-icon">☕</span>
          <span>Trinh&apos;s Tea &amp; Coffee</span>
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
          <NavLink
            to="/admin"
            className={({ isActive }) =>
              isActive ? "nav-link active" : "nav-link"
            }
          >
            Quản trị
          </NavLink>
        </nav>

        <div className="navbar-right-actions">
          <Link to="/login" className="user-pill" title="Đăng nhập giả lập (Mock Auth)">
            <span>👤 {currentUser.username}</span>
            <small>({currentUser.role})</small>
          </Link>
          <Link to="/menu" className="cart-pill">
            <span>🧾 Phiếu món</span>
            <span className="cart-badge">{cartCount}</span>
          </Link>
        </div>
      </div>
    </header>
  );
}
