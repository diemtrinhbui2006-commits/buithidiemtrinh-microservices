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
    availableItems: 0,
    tables: 0,
    occupiedTables: 0,
    orders: 0,
    completedOrders: 0,
    revenue: 0,
  });
  const [recentOrders, setRecentOrders] = useState([]);
  const [topDrinks, setTopDrinks] = useState([]);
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

        const validOrders = (orders || []).filter(
          (o) => o.status !== "CANCELLED"
        );
        const revenue = validOrders.reduce(
          (sum, o) => sum + Number(o.totalAmount || 0),
          0
        );

        const drinkCounter = {};
        validOrders.forEach((order) => {
          (order.items || []).forEach((it) => {
            const key = it.productName || `Món #${it.menuItemId}`;
            if (!drinkCounter[key]) {
              drinkCounter[key] = { name: key, qty: 0, revenue: 0 };
            }
            drinkCounter[key].qty += Number(it.quantity || 0);
            drinkCounter[key].revenue += Number(it.subtotal || 0);
          });
        });

        const sortedTop = Object.values(drinkCounter)
          .sort((a, b) => b.qty - a.qty)
          .slice(0, 5);

        setStats({
          categories: (cats || []).length,
          menuItems: (items || []).length,
          availableItems: (items || []).filter((i) => i.isAvailable !== false)
            .length,
          tables: (tables || []).length,
          occupiedTables: (tables || []).filter((t) => t.status === "OCCUPIED")
            .length,
          orders: (orders || []).length,
          completedOrders: (orders || []).filter(
            (o) => o.status === "COMPLETED"
          ).length,
          revenue,
        });
        setRecentOrders((orders || []).slice(0, 6));
        setTopDrinks(sortedTop);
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
      {error && <div className="error-box">⚠️ {error}</div>}
      {loading && <div className="info-box">Đang tải số liệu thống kê...</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">💰 Doanh thu tạm tính</div>
          <div className="stat-value stat-money">{formatPrice(stats.revenue)}</div>
          <small>{stats.completedOrders} phiếu đã hoàn thành</small>
        </div>

        <Link to="/admin/orders" className="stat-card">
          <div className="stat-label">🧾 Tổng phiếu gọi món</div>
          <div className="stat-value">{stats.orders}</div>
          <small>Xem lịch sử &amp; in hóa đơn →</small>
        </Link>

        <Link to="/admin/tables" className="stat-card">
          <div className="stat-label">🪑 Bàn đang có khách</div>
          <div className="stat-value">
            {stats.occupiedTables} / {stats.tables}
          </div>
          <small>Quản lý sơ đồ bàn →</small>
        </Link>

        <Link to="/admin/menu-items" className="stat-card">
          <div className="stat-label">☕ Món đang mở bán</div>
          <div className="stat-value">
            {stats.availableItems} / {stats.menuItems}
          </div>
          <small>{stats.categories} danh mục đồ uống</small>
        </Link>
      </div>

      <div className="dashboard-two-col">
        <div className="admin-card">
          <div className="admin-card-head">
            <h2>📜 Phiếu gọi món mới nhất</h2>
            <Link to="/admin/orders" className="detail-link">
              Xem tất cả →
            </Link>
          </div>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Mã phiếu</th>
                  <th>Khách / Bàn</th>
                  <th>Tổng tiền</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {recentOrders.length === 0 ? (
                  <tr>
                    <td colSpan="4" style={{ textAlign: "center" }}>
                      Chưa có phiếu nào
                    </td>
                  </tr>
                ) : (
                  recentOrders.map((order) => (
                    <tr key={order.orderId}>
                      <td>
                        <strong>{order.orderCode}</strong>
                      </td>
                      <td>
                        {order.customerName} (
                        {order.tableNumber
                          ? `Bàn ${order.tableNumber}`
                          : "Mang về"}
                        )
                      </td>
                      <td>
                        <strong>{formatPrice(order.totalAmount)}</strong>
                      </td>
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

        <div className="admin-card">
          <div className="admin-card-head">
            <h2>🏆 Món bán chạy nhất</h2>
            <Link to="/admin/pos" className="detail-link">
              Mở POS →
            </Link>
          </div>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Tên món</th>
                  <th>SL đã gọi</th>
                  <th>Doanh số</th>
                </tr>
              </thead>
              <tbody>
                {topDrinks.length === 0 ? (
                  <tr>
                    <td colSpan="3" style={{ textAlign: "center" }}>
                      Chưa có dữ liệu món bán
                    </td>
                  </tr>
                ) : (
                  topDrinks.map((d) => (
                    <tr key={d.name}>
                      <td>
                        <strong>{d.name}</strong>
                      </td>
                      <td>{d.qty} ly</td>
                      <td>{formatPrice(d.revenue)}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
