import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { inventoryService } from "../../services/inventoryService";
import { menuService } from "../../services/menuService";
import { orderService } from "../../services/orderService";
import { paymentService } from "../../services/paymentService";
import { tableService } from "../../services/tableService";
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
    lowIngredients: 0,
    paidRevenue: 0,
  });
  const [recentOrders, setRecentOrders] = useState([]);
  const [topDrinks, setTopDrinks] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [error, setError] = useState("");
  const [alertNotice, setAlertNotice] = useState("");
  const [loading, setLoading] = useState(true);

  const formatPrice = (value) =>
    Number(value || 0).toLocaleString("vi-VN") + " đ";

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const [
        catsRes,
        itemsRes,
        tablesRes,
        ordersRes,
        lowIngRes,
        paySumRes,
        alertsRes,
      ] = await Promise.allSettled([
        categoryService.getAll(),
        menuService.getAll(),
        tableService.getAll(),
        orderService.getAll(),
        inventoryService.getLowStock(),
        paymentService.getSummary(),
        orderService.getAlerts(),
      ]);

      const cats = catsRes.status === "fulfilled" ? catsRes.value || [] : [];
      const items = itemsRes.status === "fulfilled" ? itemsRes.value || [] : [];
      const tables =
        tablesRes.status === "fulfilled" ? tablesRes.value || [] : [];
      const orders =
        ordersRes.status === "fulfilled" ? ordersRes.value || [] : [];
      const lowIngredients =
        lowIngRes.status === "fulfilled" ? (lowIngRes.value || []).length : 0;
      const paidRevenue =
        paySumRes.status === "fulfilled"
          ? Number(paySumRes.value?.totalPaidAmount || 0)
          : 0;
      const alertList =
        alertsRes.status === "fulfilled" ? alertsRes.value || [] : [];

      const validOrders = orders.filter((o) => o.status !== "CANCELLED");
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
        categories: cats.length,
        menuItems: items.length,
        availableItems: items.filter((i) => i.isAvailable !== false).length,
        tables: tables.length,
        occupiedTables: tables.filter((t) => t.status === "OCCUPIED").length,
        orders: orders.length,
        completedOrders: orders.filter((o) => o.status === "COMPLETED").length,
        revenue,
        lowIngredients,
        paidRevenue,
      });
      setRecentOrders(orders.slice(0, 6));
      setTopDrinks(sortedTop);
      setAlerts(alertList.slice(0, 6));
    } catch (err) {
      setError(formatApiError(err, "Không thể tải thống kê tổng quan."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const triggerAllAlerts = async () => {
    setAlertNotice("");
    await Promise.allSettled([
      menuService.triggerAlertCheck(),
      inventoryService.triggerAlertCheck(),
      orderService.triggerPendingAlert(),
    ]);
    setAlertNotice("Đã kích hoạt kiểm tra cảnh báo định kỳ qua RabbitMQ!");
    setTimeout(loadDashboard, 500);
  };

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {alertNotice && <div className="info-box">🔔 {alertNotice}</div>}
      {loading && <div className="info-box">Đang tải số liệu thống kê...</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">💰 Doanh thu tạm tính</div>
          <div className="stat-value stat-money">{formatPrice(stats.revenue)}</div>
          <small>{stats.completedOrders} phiếu đã hoàn thành</small>
        </div>

        <Link to="/admin/payments" className="stat-card">
          <div className="stat-label">💳 Đã thu (Payment Service)</div>
          <div className="stat-value stat-money">
            {formatPrice(stats.paidRevenue)}
          </div>
          <small>Quản lý giao dịch thanh toán →</small>
        </Link>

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

        <Link to="/admin/inventory" className="stat-card">
          <div className="stat-label">📦 Nguyên liệu sắp hết</div>
          <div
            className="stat-value"
            style={{
              color: stats.lowIngredients > 0 ? "#dc2626" : "#16a34a",
            }}
          >
            {stats.lowIngredients}
          </div>
          <small>Quản lý kho nguyên liệu →</small>
        </Link>
      </div>

      <div className="admin-card" style={{ marginBottom: "18px" }}>
        <div className="admin-card-head" style={{ flexWrap: "wrap", gap: "8px" }}>
          <h2>🔔 Thông báo Tự động từ RabbitMQ (@Scheduled)</h2>
          <button
            type="button"
            className="btn-secondary btn-sm-pad"
            onClick={triggerAllAlerts}
          >
            ⚡ Quét cảnh báo ngay
          </button>
        </div>
        {alerts.length === 0 ? (
          <p style={{ color: "#64748b", fontSize: "0.9rem" }}>
            Chưa có cảnh báo mới trong phiên làm việc (tác vụ @Scheduled tự động
            chạy nền và gửi qua `cafe.system.alert.queue`).
          </p>
        ) : (
          <div className="alert-feed">
            {alerts.map((a, idx) => (
              <div key={idx} className="alert-feed-item">
                <span className="status-tag tag-ok">{a.sourceService}</span>
                <span className="alert-feed-msg">{a.message}</span>
                <small className="alert-feed-time">
                  {a.createdAt
                    ? new Date(a.createdAt).toLocaleTimeString("vi-VN")
                    : ""}
                </small>
              </div>
            ))}
          </div>
        )}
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
