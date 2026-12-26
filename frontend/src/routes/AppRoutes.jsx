import { Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuListPage from "../pages/client/MenuListPage";
import MenuItemDetailPage from "../pages/client/MenuItemDetailPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import OrderHistoryPage from "../pages/client/OrderHistoryPage";
import LoginPage from "../pages/client/LoginPage";
import GuestQrOrderPage from "../pages/client/GuestQrOrderPage";
import DashboardPage from "../pages/admin/DashboardPage";
import PosPage from "../pages/admin/PosPage";
import AdminHubPage from "../pages/admin/AdminHubPage";
import CategoryManagePage from "../pages/admin/CategoryManagePage";
import MenuManagePage from "../pages/admin/MenuManagePage";
import TableManagePage from "../pages/admin/TableManagePage";
import OrderManagePage from "../pages/admin/OrderManagePage";
import InventoryManagePage from "../pages/admin/InventoryManagePage";
import RecipeManagePage from "../pages/admin/RecipeManagePage";
import PaymentManagePage from "../pages/admin/PaymentManagePage";
import ReservationManagePage from "../pages/admin/ReservationManagePage";
import ShiftManagePage from "../pages/admin/ShiftManagePage";
import SupplierExpenseManagePage from "../pages/admin/SupplierExpenseManagePage";
import PromotionManagePage from "../pages/admin/PromotionManagePage";
import CustomerManagePage from "../pages/admin/CustomerManagePage";
import LoyaltyManagePage from "../pages/admin/LoyaltyManagePage";
import QrOrderManagePage from "../pages/admin/QrOrderManagePage";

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
        <Route path="/tai-khoan" element={<LoginPage />} />
      </Route>

      <Route path="/guest-order" element={<GuestQrOrderPage />} />

      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="pos" element={<PosPage />} />
        <Route path="customer-hub" element={<AdminHubPage hubKey="customer" />} />
        <Route path="menu-hub" element={<AdminHubPage hubKey="menu" />} />
        <Route path="operations" element={<AdminHubPage hubKey="operations" />} />
        <Route path="categories" element={<CategoryManagePage />} />
        <Route path="menu-items" element={<MenuManagePage />} />
        <Route path="tables" element={<TableManagePage />} />
        <Route path="orders" element={<OrderManagePage />} />
        <Route path="inventory" element={<InventoryManagePage />} />
        <Route path="recipes" element={<RecipeManagePage />} />
        <Route path="payments" element={<PaymentManagePage />} />
        <Route path="reservations" element={<ReservationManagePage />} />
        <Route path="shifts" element={<ShiftManagePage />} />
        <Route path="suppliers" element={<SupplierExpenseManagePage />} />
        <Route path="promotions" element={<PromotionManagePage />} />
        <Route path="customers" element={<CustomerManagePage />} />
        <Route path="loyalty" element={<LoyaltyManagePage />} />
        <Route path="qr-orders" element={<QrOrderManagePage />} />
      </Route>
    </Routes>
  );
}
