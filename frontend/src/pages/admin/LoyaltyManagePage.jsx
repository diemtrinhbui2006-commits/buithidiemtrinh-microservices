import { useEffect, useState } from "react";
import { customerService } from "../../services/operationsService";
import { formatApiError } from "../../utils/errorHelper";

export default function LoyaltyManagePage() {
  const [customers, setCustomers] = useState([]);
  const [rewards, setRewards] = useState([]);
  const [entries, setEntries] = useState([]);
  const [selectedCustomerId, setSelectedCustomerId] = useState("");
  const [redeemPoints, setRedeemPoints] = useState(20);
  const [redeemNote, setRedeemNote] = useState("");
  const [rewardForm, setRewardForm] = useState({
    code: "",
    name: "",
    pointsRequired: 50,
    discountAmount: 20000,
    description: "",
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatPrice = (val) => Number(val || 0).toLocaleString("vi-VN") + " đ";

  const loadData = async () => {
    try {
      setError("");
      const [custList, rewardList, entryList] = await Promise.all([
        customerService.getAll(),
        customerService.getRewards(),
        customerService.getRecentEntries(),
      ]);
      setCustomers(custList || []);
      setRewards(rewardList || []);
      setEntries(entryList || []);
      if (!selectedCustomerId && custList?.length > 0) {
        setSelectedCustomerId(String(custList[0].id));
      }
    } catch (err) {
      setError(formatApiError(err, "Không thể tải dữ liệu điểm thưởng."));
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const selectedCustomer = customers.find(
    (c) => Number(c.id) === Number(selectedCustomerId)
  );

  const handleRedeemReward = async (rewardId) => {
    if (!selectedCustomerId) return;
    setError("");
    setSuccess("");
    try {
      const res = await customerService.redeemReward(selectedCustomerId, rewardId);
      setSuccess(
        `Đã đổi phần thưởng "${res.reward?.name}" cho ${res.customer?.name} (còn ${res.customer?.loyaltyPoints} điểm)!`
      );
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể đổi phần thưởng."));
    }
  };

  const handleRedeemManual = async (e) => {
    e.preventDefault();
    if (!selectedCustomerId) return;
    setError("");
    setSuccess("");
    try {
      const res = await customerService.redeemPoints(selectedCustomerId, {
        points: Number(redeemPoints),
        note: redeemNote.trim(),
      });
      setSuccess(
        `Đã trừ ${redeemPoints} điểm của ${res.customer?.name} (còn ${res.customer?.loyaltyPoints} điểm).`
      );
      setRedeemNote("");
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể đổi điểm."));
    }
  };

  const handleAddReward = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      await customerService.createReward({
        code: rewardForm.code.trim().toUpperCase(),
        name: rewardForm.name.trim(),
        pointsRequired: Number(rewardForm.pointsRequired),
        discountAmount: Number(rewardForm.discountAmount || 0),
        description: rewardForm.description.trim(),
        active: true,
      });
      setSuccess("Đã tạo gói quà đổi điểm mới!");
      setRewardForm({
        code: "",
        name: "",
        pointsRequired: 50,
        discountAmount: 20000,
        description: "",
      });
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể tạo phần thưởng."));
    }
  };

  return (
    <div className="admin-page-content">
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="success-box">✅ {success}</div>}

      <div className="admin-grid-2">
        <section className="card">
          <h3 className="card-heading">🏆 Đổi điểm thưởng cho Khách hàng</h3>
          <div className="admin-form">
            <label>
              Chọn khách hàng thành viên
              <select
                value={selectedCustomerId}
                onChange={(e) => setSelectedCustomerId(e.target.value)}
              >
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.phone}) · {c.loyaltyPoints} điểm ({c.tier})
                  </option>
                ))}
              </select>
            </label>

            {selectedCustomer && (
              <div
                style={{
                  padding: "12px",
                  borderRadius: "10px",
                  background: "#fffbeb",
                  border: "1px solid #fde68a",
                  fontSize: "0.9rem",
                }}
              >
                <strong>{selectedCustomer.name}</strong> · Hạng{" "}
                <strong>{selectedCustomer.tier}</strong> · Hiện có{" "}
                <strong style={{ color: "#d97706" }}>
                  {selectedCustomer.loyaltyPoints} điểm
                </strong>
              </div>
            )}

            <h4 style={{ marginTop: "8px", fontSize: "0.92rem" }}>
              Đổi nhanh theo danh mục quà tặng:
            </h4>
            <div style={{ display: "grid", gap: "8px" }}>
              {rewards.map((rw) => (
                <div
                  key={rw.id}
                  style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    padding: "10px 12px",
                    borderRadius: "10px",
                    border: "1px solid #e2e8f0",
                  }}
                >
                  <div>
                    <strong>{rw.name}</strong>
                    <div className="sub-text">
                      {rw.pointsRequired} điểm · Trị giá {formatPrice(rw.discountAmount)}
                    </div>
                  </div>
                  <button
                    type="button"
                    className="btn-primary btn-xs"
                    disabled={
                      !selectedCustomer ||
                      selectedCustomer.loyaltyPoints < rw.pointsRequired
                    }
                    onClick={() => handleRedeemReward(rw.id)}
                  >
                    Đổi ngay
                  </button>
                </div>
              ))}
            </div>

            <form onSubmit={handleRedeemManual} className="admin-form" style={{ marginTop: "12px" }}>
              <h4 style={{ fontSize: "0.92rem" }}>Hoặc trừ điểm thủ công:</h4>
              <div className="form-row-2">
                <label>
                  Số điểm đổi
                  <input
                    type="number"
                    min="1"
                    required
                    value={redeemPoints}
                    onChange={(e) => setRedeemPoints(e.target.value)}
                  />
                </label>
                <label>
                  Ghi chú
                  <input
                    type="text"
                    value={redeemNote}
                    onChange={(e) => setRedeemNote(e.target.value)}
                    placeholder="VD: Đổi voucher tại quầy"
                  />
                </label>
              </div>
              <button type="submit" className="btn-secondary">
                🎁 Xác nhận trừ điểm
              </button>
            </form>
          </div>
        </section>

        <section className="card">
          <h3 className="card-heading">➕ Thêm Gói quà đổi điểm</h3>
          <form onSubmit={handleAddReward} className="admin-form" style={{ marginBottom: "18px" }}>
            <div className="form-row-2">
              <label>
                Mã ưu đãi *
                <input
                  type="text"
                  required
                  value={rewardForm.code}
                  onChange={(e) => setRewardForm({ ...rewardForm, code: e.target.value.toUpperCase() })}
                  placeholder="RW-CAKE"
                />
              </label>
              <label>
                Tên phần thưởng *
                <input
                  type="text"
                  required
                  value={rewardForm.name}
                  onChange={(e) => setRewardForm({ ...rewardForm, name: e.target.value })}
                  placeholder="Tặng 1 bánh ngọt"
                />
              </label>
            </div>
            <div className="form-row-2">
              <label>
                Điểm cần đổi *
                <input
                  type="number"
                  min="1"
                  required
                  value={rewardForm.pointsRequired}
                  onChange={(e) => setRewardForm({ ...rewardForm, pointsRequired: e.target.value })}
                />
              </label>
              <label>
                Giá trị quy đổi (VNĐ)
                <input
                  type="number"
                  min="0"
                  value={rewardForm.discountAmount}
                  onChange={(e) => setRewardForm({ ...rewardForm, discountAmount: e.target.value })}
                />
              </label>
            </div>
            <button type="submit" className="btn-primary">
              💾 Lưu Gói quà
            </button>
          </form>

          <h3 className="card-heading">📜 Lịch sử Tích &amp; Đổi điểm gần đây</h3>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Khách hàng</th>
                  <th>Loại</th>
                  <th>Điểm</th>
                  <th>Nội dung</th>
                </tr>
              </thead>
              <tbody>
                {entries.map((en) => (
                  <tr key={en.id}>
                    <td><strong>{en.customerName}</strong></td>
                    <td>
                      <span className={`status-pill ${en.entryType === "EARN" ? "completed" : "pending"}`}>
                        {en.entryType}
                      </span>
                    </td>
                    <td style={{ fontWeight: 700, color: en.pointsChange >= 0 ? "#16a34a" : "#dc2626" }}>
                      {en.pointsChange >= 0 ? `+${en.pointsChange}` : en.pointsChange}
                    </td>
                    <td>{en.description}</td>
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
