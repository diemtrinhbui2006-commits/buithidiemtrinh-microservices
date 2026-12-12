import { Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuListPage from "../pages/client/MenuListPage";
import MenuItemDetailPage from "../pages/client/MenuItemDetailPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import OrderHistoryPage from "../pages/client/OrderHistoryPage";
import LoginPage from "../pages/client/LoginPage";
import DashboardPage from "../pages/admin/DashboardPage";
import PosPage from "../pages/admin/PosPage";
import CategoryManagePage from "../pages/admin/CategoryManagePage";
import MenuManagePage from "../pages/admin/MenuManagePage";
import TableManagePage from "../pages/admin/TableManagePage";
import OrderManagePage from "../pages/admin/OrderManagePage";
import InventoryManagePage from "../pages/admin/InventoryManagePage";
import PaymentManagePage from "../pages/admin/PaymentManagePage";

export default function AppRoutes({ selectedItems, setSelectedItems }) {
  const cartCount = selectedItems.reduce(
    (sum, item) => sum + Number(item.quantity || 1),
    0
  );

  return (
    <Routes>
      <Route element={<ClientLayout cartCount={cartCount} />}>
        <Route path="/" element={<HomePage />} />
        <Route
          path="/menu"
          element={
            <MenuListPage
              selectedItems={selectedItems}
              setSelectedItems={setSelectedItems}
            />
          }
        />
        <Route
          path="/menu/:id"
          element={<MenuItemDetailPage setSelectedItems={setSelectedItems} />}
        />
        <Route path="/order-success" element={<OrderSuccessPage />} />
        <Route path="/orders" element={<OrderHistoryPage />} />
        <Route path="/login" element={<LoginPage />} />
      </Route>

      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="pos" element={<PosPage />} />
        <Route path="categories" element={<CategoryManagePage />} />
        <Route path="menu-items" element={<MenuManagePage />} />
        <Route path="tables" element={<TableManagePage />} />
        <Route path="orders" element={<OrderManagePage />} />
        <Route path="inventory" element={<InventoryManagePage />} />
        <Route path="payments" element={<PaymentManagePage />} />
      </Route>
    </Routes>
  );
}
