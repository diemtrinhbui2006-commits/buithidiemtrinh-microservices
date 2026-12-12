import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  getCurrentUser,
  loginMock,
  MOCK_USERS,
} from "../../services/authService";

export default function LoginPage() {
  const navigate = useNavigate();
  const [currentUser, setCurrentUser] = useState(getCurrentUser());
  const [username, setUsername] = useState(currentUser.username);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const handleLogin = (e) => {
    e.preventDefault();
    setError("");
    setMessage("");

    const matched = MOCK_USERS.find(
      (u) => u.username.toLowerCase() === username.trim().toLowerCase()
    );
    if (!matched) {
      setError(
        "Tài khoản không hợp lệ! Thử chọn nhanh: admin, cashier hoặc customer."
      );
      return;
    }

    const logged = loginMock(matched.username);
    setCurrentUser(logged);
    setMessage(`Đã chuyển sang tài khoản ${logged.fullName} (${logged.role})!`);
    if (logged.role === "CLIENT") {
      navigate("/menu");
    } else {
      navigate("/admin");
    }
  };

  const quickSelect = (u) => {
    const logged = loginMock(u.username);
    setCurrentUser(logged);
    setUsername(logged.username);
    setError("");
    setMessage(`Đã đăng nhập giả lập: ${logged.fullName} (${logged.role})`);
  };

  return (
    <div className="login-page-wrap">
      <div className="admin-card login-card">
        <h1>🔐 Đăng nhập Giả lập (Mock Auth)</h1>
        <p className="login-sub">
          Phục vụ kiểm thử phân vai Admin / Thu ngân / Khách hàng (Lab 05 · chưa
          dùng JWT).
        </p>

        {error && <div className="error-box">⚠️ {error}</div>}
        {message && <div className="info-box">✅ {message}</div>}

        <div className="mock-active-banner">
          Đang đăng nhập: <strong>{currentUser.fullName}</strong> (
          <span>{currentUser.role}</span>)
        </div>

        <form onSubmit={handleLogin} className="login-form">
          <div className="form-group">
            <label>Tên đăng nhập (admin / cashier / customer)</label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Nhập username..."
              required
            />
          </div>
          <button type="submit" className="btn-primary">
            Đăng nhập &amp; Điều hướng
          </button>
        </form>

        <div className="mock-roles-list">
          <h3>Chọn nhanh tài khoản mẫu:</h3>
          <div className="mock-role-grid">
            {MOCK_USERS.map((u) => (
              <button
                type="button"
                key={u.id}
                className={`mock-role-btn ${
                  currentUser.username === u.username ? "active" : ""
                }`}
                onClick={() => quickSelect(u)}
              >
                <span className="mock-role-avatar">{u.avatar}</span>
                <div>
                  <strong>{u.fullName}</strong>
                  <small>
                    @{u.username} · {u.roleLabel}
                  </small>
                </div>
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
