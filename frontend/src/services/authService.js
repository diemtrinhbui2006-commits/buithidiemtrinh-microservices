// Mock Authentication (Lab 05 Cau D.3)
// Tap trung tai 1 vi tri de de dang thay the bang Auth Service / JWT o cac Lab sau.

const STORAGE_KEY = "cafe_mock_current_user";

export const MOCK_USERS = [
  {
    id: 1,
    username: "admin",
    fullName: "Nguyễn Quản Trị",
    role: "ADMIN",
    roleLabel: "Quản trị viên hệ thống",
    avatar: "QT",
  },
  {
    id: 2,
    username: "cashier",
    fullName: "Nguyễn Minh Thu ngân",
    role: "STAFF",
    roleLabel: "Nhân viên Thu ngân / POS",
    avatar: "TN",
  },
  {
    id: 3,
    username: "customer",
    fullName: "Trần Khách Thành viên",
    role: "CLIENT",
    roleLabel: "Khách hàng",
    avatar: "KH",
  },
];

export const getCurrentUser = () => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && parsed.username) return parsed;
    }
  } catch {
    // Chua dang nhap
  }
  return null;
};

export const loginMock = (username) => {
  const found = MOCK_USERS.find(
    (u) => u.username.toLowerCase() === String(username || "").trim().toLowerCase()
  );
  if (!found) return null;
  localStorage.setItem(STORAGE_KEY, JSON.stringify(found));
  window.dispatchEvent(new Event("mock-auth-changed"));
  return found;
};

export const logoutMock = () => {
  localStorage.removeItem(STORAGE_KEY);
  window.dispatchEvent(new Event("mock-auth-changed"));
  return null;
};

export const isAdminOrStaff = (user = getCurrentUser()) =>
  Boolean(user && (user.role === "ADMIN" || user.role === "STAFF"));
