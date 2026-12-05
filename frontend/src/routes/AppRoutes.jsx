import { Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuListPage from "../pages/client/MenuListPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import DashboardPage from "../pages/admin/DashboardPage";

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
        <Route path="/order-success" element={<OrderSuccessPage />} />
      </Route>

      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
      </Route>
    </Routes>
  );
}
