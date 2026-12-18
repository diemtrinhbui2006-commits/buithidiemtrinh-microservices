import { useEffect, useState } from "react";
import { inventoryService } from "../../services/inventoryService";
import { expenseService, supplierService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function SupplierExpenseManagePage() {
  const [suppliers, setSuppliers] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [ingredients, setIngredients] = useState([]);

  const [supForm, setSupForm] = useState({
    name: "",
    contactName: "",
    phone: "",
    email: "",
    address: "",
  });

  const [expForm, setExpForm] = useState({
    description: "",
    category: "INGREDIENT",
    amount: "",
    paymentMethod: "CASH",
    supplierId: "",
    ingredientId: "",
    stockQuantity: "",
  });

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setError("");
      const [s, e, ing] = await Promise.all([
        supplierService.getAll(),
        expenseService.getAll(),
        inventoryService.getAll(),
      ]);
      setSuppliers(s || []);
      setExpenses(e || []);
      setIngredients(ing || []);
    } catch (err) {
      setError(formatApiError(err, "Không thể tải dữ liệu nhà cung cấp & chi phí."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleAddSupplier = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      await supplierService.create(supForm);
      setSuccess("Đã thêm nhà cung cấp mới!");
      setSupForm({ name: "", contactName: "", phone: "", email: "", address: "" });
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể thêm nhà cung cấp."));
    }
  };

  const handleDeleteSupplier = async (id) => {
    try {
      await supplierService.remove(id);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa nhà cung cấp."));
    }
  };

  const handleAddExpense = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      await expenseService.create({
        description: expForm.description.trim(),
        category: expForm.category,
        amount: Number(expForm.amount),
        paymentMethod: expForm.paymentMethod,
        supplierId: expForm.supplierId ? Number(expForm.supplierId) : null,
        ingredientId: expForm.ingredientId ? Number(expForm.ingredientId) : null,
        stockQuantity:
          expForm.ingredientId && expForm.stockQuantity
            ? Number(expForm.stockQuantity)
            : null,
      });
      setSuccess("Đã lưu phiếu chi (và cập nhật nhập kho nếu có chọn nguyên liệu)!");
      setExpForm({
        description: "",
        category: "INGREDIENT",
        amount: "",
        paymentMethod: "CASH",
        supplierId: "",
        ingredientId: "",
        stockQuantity: "",
      });
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo phiếu chi."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          <h3 className="card-heading">🏭 Thêm Nhà cung cấp</h3>
          <form onSubmit={handleAddSupplier} className="admin-form">
            <label>
              Tên nhà cung cấp *
              <input
                type="text"
                required
                value={supForm.name}
                onChange={(e) => setSupForm({ ...supForm, name: e.target.value })}
                placeholder="VD: Cà phê Đà Lạt..."
              />
            </label>
            <div className="form-row-2">
              <label>
                Người liên hệ
                <input
                  type="text"
                  value={supForm.contactName}
                  onChange={(e) => setSupForm({ ...supForm, contactName: e.target.value })}
                />
              </label>
              <label>
                Điện thoại
                <input
                  type="text"
                  value={supForm.phone}
                  onChange={(e) => setSupForm({ ...supForm, phone: e.target.value })}
                />
              </label>
            </div>
            <label>
              Địa chỉ
              <input
                type="text"
                value={supForm.address}
                onChange={(e) => setSupForm({ ...supForm, address: e.target.value })}
              />
            </label>
            <button type="submit" className="btn-primary">
              ➕ Lưu Nhà cung cấp
            </button>
          </form>

          <hr style={{ margin: "18px 0", borderColor: "#e2e8f0" }} />

          <h3 className="card-heading">💸 Lập Phiếu chi &amp; Nhập kho</h3>
          <form onSubmit={handleAddExpense} className="admin-form">
            <label>
              Nội dung chi *
              <input
                type="text"
                required
                value={expForm.description}
                onChange={(e) => setExpForm({ ...expForm, description: e.target.value })}
                placeholder="VD: Nhập 10kg hạt Arabica"
              />
            </label>
            <div className="form-row-2">
              <label>
                Loại chi phí
                <select
                  value={expForm.category}
                  onChange={(e) => setExpForm({ ...expForm, category: e.target.value })}
                >
                  <option value="INGREDIENT">Nhập nguyên liệu</option>
                  <option value="UTILITY">Điện / Nước / Mặt bằng</option>
                  <option value="SALARY">Lương nhân viên</option>
                  <option value="OTHER">Chi phí khác</option>
                </select>
              </label>
              <label>
                Số tiền (VNĐ) *
                <input
                  type="number"
                  min="1000"
                  required
                  value={expForm.amount}
                  onChange={(e) => setExpForm({ ...expForm, amount: e.target.value })}
                />
              </label>
            </div>

            <div className="form-row-2">
              <label>
                Nhà cung cấp (tùy chọn)
                <select
                  value={expForm.supplierId}
                  onChange={(e) => setExpForm({ ...expForm, supplierId: e.target.value })}
                >
                  <option value="">-- Không chọn --</option>
                  {suppliers.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.name}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Hình thức chi
                <select
                  value={expForm.paymentMethod}
                  onChange={(e) => setExpForm({ ...expForm, paymentMethod: e.target.value })}
                >
                  <option value="CASH">Tiền mặt</option>
                  <option value="TRANSFER">Chuyển khoản</option>
                </select>
              </label>
            </div>

            <div className="form-row-2">
              <label>
                Cộng vào kho nguyên liệu
                <select
                  value={expForm.ingredientId}
                  onChange={(e) => setExpForm({ ...expForm, ingredientId: e.target.value })}
                >
                  <option value="">-- Không nhập kho --</option>
                  {ingredients.map((i) => (
                    <option key={i.id} value={i.id}>
                      {i.name} ({i.unit})
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Số lượng nhập thêm
                <input
                  type="number"
                  min="0"
                  step="1"
                  disabled={!expForm.ingredientId}
                  value={expForm.stockQuantity}
                  onChange={(e) => setExpForm({ ...expForm, stockQuantity: e.target.value })}
                  placeholder="VD: 1000"
                />
              </label>
            </div>

            <button type="submit" className="btn-order-submit">
              💾 Ghi nhận Phiếu chi
            </button>
          </form>
        </section>

        <section className="card">
          <h3 className="card-heading">🏭 Nhà cung cấp ({suppliers.length})</h3>
          <div className="table-wrap" style={{ marginBottom: "20px" }}>
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Tên NCC</th>
                  <th>Liên hệ</th>
                  <th>Xóa</th>
                </tr>
              </thead>
              <tbody>
                {suppliers.map((s) => (
                  <tr key={s.id}>
                    <td>
                      <strong>{s.name}</strong>
                      <div className="sub-text">{s.address || "-"}</div>
                    </td>
                    <td>
                      <div>{s.contactName || "-"}</div>
                      <div className="sub-text">{s.phone || "-"}</div>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn-danger btn-xs"
                        onClick={() => handleDeleteSupplier(s.id)}
                      >
                        Xóa
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <h3 className="card-heading">💸 Lịch sử Phiếu chi ({expenses.length})</h3>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Nội dung</th>
                  <th>Phân loại</th>
                  <th>Số tiền</th>
                </tr>
              </thead>
              <tbody>
                {expenses.map((ex) => (
                  <tr key={ex.id}>
                    <td>
                      <strong>{ex.description}</strong>
                      <div className="sub-text">
                        {ex.supplierName ? `NCC: ${ex.supplierName}` : ""}
                        {ex.ingredientName ? ` · +${ex.stockQuantity} ${ex.ingredientName}` : ""}
                      </div>
                    </td>
                    <td>{ex.category}</td>
                    <td>
                      <strong>{formatPrice(ex.amount)}</strong>
                      <div className="sub-text">{ex.paymentMethod}</div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  );
}
