import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuService } from "../../services/menuService";
import { tableService } from "../../services/tableService";
import { orderService } from "../../services/orderService";
import { formatApiError } from "../../utils/errorHelper";

export default function DashboardPage() {
  const [stats, setStats] = useState({
    categories: 0,
    menuItems: 0,
    tables: 0,
    emptyTables: 0,
    orders: 0,
    revenue: 0,
  });
  const [recentOrders, setRecentOrders] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  useEffect(() => {
    async function loadDashboard() {
      try {
        setLoading(true);
        const [cats, items, tables, orders] = await Promise.all([
          categoryService.getAll(),
          menuService.getAll(),
          tableService.getAll(),
          orderService.getAll(),
        ]);

        const revenue = (orders || [])
          .filter((o) => o.status !== "CANCELLED")
          .reduce((sum, o) => sum + Number(o.totalAmount || 0), 0);

        setStats({
          categories: (cats || []).length,
          menuItems: (items || []).length,
          tables: (tables || []).length,
          emptyTables: (tables || []).filter((t) => t.status === "EMPTY").length,
          orders: (orders || []).length,
          revenue,
        });
        setRecentOrders((orders || []).slice(0, 5));
      } catch (err) {
        setError(formatApiError(err, "Không thể tải thống kê tổng quan."));
      } finally {
        setLoading(false);
      }
    }
    loadDashboard();
  }, []);

  return (
    <div>
      <h1 className="admin-page-title">📊 Tổng quan Hệ thống Quán Nước</h1>
      <p className="admin-page-sub">
        Theo dõi dữ liệu thực tế từ Menu Service (MySQL) và Order Service (SQL
        Server).
      </p>

      {error && <div className="error-box">⚠️ {error}</div>}
      {loading && <div className="info-box">Đang tải số liệu thống kê...</div>}

      <div className="stats-grid">
        <Link to="/admin/categories" className="stat-card">
          <div className="stat-label">Danh mục đồ uống</div>
          <div className="stat-value">{stats.categories}</div>
        </Link>
        <Link to="/admin/menu-items" className="stat-card">
          <div className="stat-label">Món trong thực đơn</div>
          <div className="stat-value">{stats.menuItems}</div>
        </Link>
        <Link to="/admin/tables" className="stat-card">
          <div className="stat-label">Bàn trống / Tổng bàn</div>
          <div className="stat-value">
            {stats.emptyTables} / {stats.tables}
          </div>
        </Link>
        <Link to="/admin/orders" className="stat-card">
          <div className="stat-label">Phiếu gọi món</div>
          <div className="stat-value">{stats.orders}</div>
        </Link>
        <div className="stat-card">
          <div className="stat-label">Tổng doanh thu tạm tính</div>
          <div className="stat-value stat-money">{formatPrice(stats.revenue)}</div>
        </div>
      </div>

      <div className="admin-card">
        <div className="admin-card-head">
          <h2>Phiếu gọi món mới nhất</h2>
          <Link to="/admin/orders" className="detail-link">
            Xem tất cả →
          </Link>
        </div>

        <div className="table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã phiếu</th>
                <th>Khách hàng</th>
                <th>Bàn / Hình thức</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {recentOrders.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: "center" }}>
                    Chưa có phiếu gọi món nào
                  </td>
                </tr>
              ) : (
                recentOrders.map((order) => (
                  <tr key={order.orderId}>
                    <td>
                      <strong>{order.orderCode}</strong>
                    </td>
                    <td>{order.customerName}</td>
                    <td>
                      {order.tableNumber
                        ? `Bàn ${order.tableNumber}`
                        : "Mang về"}
                    </td>
                    <td>{formatPrice(order.totalAmount)}</td>
                    <td>
                      <span className="status-tag tag-ok">{order.status}</span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
