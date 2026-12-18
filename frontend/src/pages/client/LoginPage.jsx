import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { loginMock, MOCK_USERS } from "../../services/authService";

export default function LoginPage({ isModal = false, onClose }) {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");

  const handleLogin = (e) => {
    e.preventDefault();
    setError("");

    const normalizedUser = username.trim().toLowerCase();
    const matched = MOCK_USERS.find(
      (u) => u.username.toLowerCase() === normalizedUser
    );

    if (!matched || !password.trim()) {
      setError("Tên đăng nhập hoặc mật khẩu không chính xác.");
      return;
    }

    const logged = loginMock(matched.username);
    if (onClose) onClose();
    if (logged.role === "CLIENT") {
      navigate("/menu");
    } else {
      navigate("/admin");
    }
  };

  const card = (
    <div
      className="chintyn-login-card"
      style={{ position: "relative" }}
      onClick={(e) => e.stopPropagation()}
    >
      {isModal && onClose && (
        <button
          type="button"
          className="chintyn-modal-close"
          onClick={onClose}
          aria-label="Đóng"
        >
          ✕
        </button>
      )}

      <div className="chintyn-login-brand">
        <div className="chintyn-login-logo">☕</div>
        <span className="chintyn-login-eyebrow">MỘC LAM COFFEE &amp; TEA</span>
        <h1>Đăng Nhập</h1>
        <p>Đăng nhập để truy cập hệ thống quản lý &amp; bán hàng</p>
      </div>

      {error && <div className="error-box">⚠️ {error}</div>}

      <form onSubmit={handleLogin} className="chintyn-login-form">
        <label className="chintyn-login-field">
          <span>Tên đăng nhập</span>
          <input
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="Nhập tên đăng nhập"
            autoComplete="username"
            required
          />
        </label>

        <label className="chintyn-login-field">
          <span>Mật khẩu</span>
          <div className="chintyn-pwd-wrap">
            <input
              type={showPassword ? "text" : "password"}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Nhập mật khẩu"
              autoComplete="current-password"
              required
            />
            <button
              type="button"
              className="chintyn-pwd-toggle"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-label={showPassword ? "Ẩn mật khẩu" : "Hiện mật khẩu"}
            >
              {showPassword ? "🙈" : "👁️"}
            </button>
          </div>
        </label>

        <button type="submit" className="chintyn-login-submit">
          Đăng nhập
        </button>
      </form>
    </div>
  );

  if (isModal) {
    return (
      <div className="chintyn-auth-backdrop" onClick={onClose}>
        {card}
      </div>
    );
  }

  return <div className="chintyn-login-page">{card}</div>;
}
