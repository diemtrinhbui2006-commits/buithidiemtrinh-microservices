import { useEffect, useState } from "react";
import { inventoryService, recipeService } from "../../services/inventoryService";
import { formatApiError } from "../../utils/errorHelper";

const EMPTY_LINE = {
  ingredientId: "",
  quantity: "",
  role: "BASE",
  sugarSensitive: false,
};

const EMPTY_FORM = {
  drinkName: "",
  categoryGroup: "Trà Sữa Quá Đậm Trà",
  size: "L",
  cupVolumeMl: 700,
  sugarRuleType: "TEA_TOP_UP",
  defaultSugarLevel: "100%",
  note: "",
  active: true,
  ingredients: [{ ...EMPTY_LINE }],
};

const SIZE_VOLUME_MAP = {
  L: 700,
  XL: 1000,
  "2XL": 1300,
  ALL: 0,
};

const SUGAR_RULE_LABELS = {
  TEA_TOP_UP: "Trà sữa: giảm đường -> bù cốt trà",
  SYRUP_REDUCTION: "Trà / Latte: giảm trực tiếp đường / bum",
  TARO_MILK: "Khoai môn sữa tươi: 50%/30% -> 1/2 đường",
  NONE: "Không gia giảm đường",
};

export default function RecipeManagePage() {
  const [recipes, setRecipes] = useState([]);
  const [ingredients, setIngredients] = useState([]);
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [searchQ, setSearchQ] = useState("");
  const [filterSize, setFilterSize] = useState("");
  const [filterGroup, setFilterGroup] = useState("");

  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const [previewParams, setPreviewParams] = useState({
    recipeId: "",
    sugarLevel: "100%",
    quantity: 1,
  });
  const [previewData, setPreviewData] = useState(null);
  const [previewLoading, setPreviewLoading] = useState(false);

  const loadData = async () => {
    setLoading(true);
    setError("");
    try {
      const [recipeList, ingList, groupList] = await Promise.all([
        recipeService.getAll(),
        inventoryService.getAll(),
        recipeService.getGroups(),
      ]);
      setRecipes(Array.isArray(recipeList) ? recipeList : []);
      setIngredients(Array.isArray(ingList) ? ingList : []);
      setGroups(Array.isArray(groupList) ? groupList : []);
      if (!previewParams.recipeId && Array.isArray(recipeList) && recipeList.length > 0) {
        setPreviewParams((prev) => ({ ...prev, recipeId: String(recipeList[0].id) }));
      }
    } catch (err) {
      setError(formatApiError(err, "Không thể tải danh sách công thức pha chế."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const runPreview = async (recipeIdVal, sugarVal, qtyVal) => {
    if (!recipeIdVal) {
      setPreviewData(null);
      return;
    }
    setPreviewLoading(true);
    try {
      const data = await recipeService.preview({
        recipeId: Number(recipeIdVal),
        sugarLevel: sugarVal,
        quantity: Number(qtyVal || 1),
      });
      setPreviewData(data);
    } catch (err) {
      setError(formatApiError(err, "Không thể mô phỏng định lượng."));
    } finally {
      setPreviewLoading(false);
    }
  };

  useEffect(() => {
    if (previewParams.recipeId) {
      runPreview(previewParams.recipeId, previewParams.sugarLevel, previewParams.quantity);
    }
  }, [previewParams.recipeId, previewParams.sugarLevel, previewParams.quantity]);

  const handleSizeChange = (newSize) => {
    setForm((prev) => ({
      ...prev,
      size: newSize,
      cupVolumeMl: SIZE_VOLUME_MAP[newSize] ?? 700,
    }));
  };

  const updateLine = (index, field, value) => {
    setForm((prev) => ({
      ...prev,
      ingredients: prev.ingredients.map((line, i) =>
        i === index ? { ...line, [field]: value } : line
      ),
    }));
  };

  const addLine = () => {
    setForm((prev) => ({
      ...prev,
      ingredients: [...prev.ingredients, { ...EMPTY_LINE }],
    }));
  };

  const removeLine = (index) => {
    setForm((prev) => ({
      ...prev,
      ingredients:
        prev.ingredients.length > 1
          ? prev.ingredients.filter((_, i) => i !== index)
          : prev.ingredients,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError("");
    setSuccess("");
    try {
      const payload = {
        drinkName: form.drinkName.trim(),
        categoryGroup: form.categoryGroup.trim(),
        size: form.size,
        cupVolumeMl: Number(form.cupVolumeMl || 0),
        sugarRuleType: form.sugarRuleType,
        defaultSugarLevel: form.defaultSugarLevel,
        note: form.note,
        active: Boolean(form.active),
        ingredients: form.ingredients
          .filter((l) => l.ingredientId && Number(l.quantity) > 0)
          .map((l) => ({
            ingredientId: Number(l.ingredientId),
            quantity: Number(l.quantity),
            role: l.role,
            sugarSensitive: Boolean(l.sugarSensitive),
          })),
      };

      if (payload.ingredients.length === 0) {
        setError("Vui lòng chọn ít nhất 1 nguyên liệu có định lượng > 0.");
        setSubmitting(false);
        return;
      }

      if (editingId) {
        await recipeService.update(editingId, payload);
        setSuccess(`Đã cập nhật công thức "${payload.drinkName}" (${payload.size})!`);
      } else {
        await recipeService.create(payload);
        setSuccess(`Đã thêm công thức mới "${payload.drinkName}" (${payload.size})!`);
      }
      setEditingId(null);
      setForm(EMPTY_FORM);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể lưu công thức pha chế."));
    } finally {
      setSubmitting(false);
    }
  };

  const startEdit = (recipe) => {
    setEditingId(recipe.id);
    setForm({
      drinkName: recipe.drinkName || "",
      categoryGroup: recipe.categoryGroup || "Trà sữa đậm trà",
      size: recipe.size || "L",
      cupVolumeMl: recipe.cupVolumeMl ?? 700,
      sugarRuleType: recipe.sugarRuleType || "NONE",
      defaultSugarLevel: recipe.defaultSugarLevel || "100%",
      note: recipe.note || "",
      active: recipe.active ?? true,
      ingredients:
        recipe.ingredients && recipe.ingredients.length > 0
          ? recipe.ingredients.map((l) => ({
              ingredientId: String(l.ingredientId),
              quantity: String(l.quantity),
              role: l.role || "BASE",
              sugarSensitive: Boolean(l.sugarSensitive),
            }))
          : [{ ...EMPTY_LINE }],
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDelete = async (id, name, size) => {
    if (!window.confirm(`Xóa công thức "${name}" (${size})?`)) return;
    setError("");
    setSuccess("");
    try {
      await recipeService.remove(id);
      setSuccess(`Đã xóa công thức "${name}" (${size}).`);
      await loadData();
    } catch (err) {
      setError(formatApiError(err, "Không thể xóa công thức."));
    }
  };

  const kw = searchQ.trim().toLowerCase();
  const filtered = recipes.filter((r) => {
    const matchKw =
      !kw ||
      (r.drinkName || "").toLowerCase().includes(kw) ||
      (r.categoryGroup || "").toLowerCase().includes(kw);
    const matchSize = !filterSize || r.size === filterSize;
    const matchGroup = !filterGroup || r.categoryGroup === filterGroup;
    return matchKw && matchSize && matchGroup;
  });

  return (
    <div>
      {error && <div className="error-box">⚠️ {error}</div>}
      {success && <div className="info-box">✅ {success}</div>}

      <div className="stats-grid" style={{ marginBottom: "18px" }}>
        <div className="stat-card">
          <div className="stat-label">🧪 Tổng công thức định lượng</div>
          <div className="stat-value">{recipes.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">📂 Nhóm công thức</div>
          <div className="stat-value">{groups.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">📦 Nguyên liệu trong kho</div>
          <div className="stat-value">{ingredients.length}</div>
        </div>
      </div>

      <div className="admin-card">
        <div className="admin-card-head">
          <h2>🔬 Mô phỏng trừ kho theo Size & Mức đường</h2>
        </div>
        <div className="admin-form-grid">
          <div className="form-group">
            <label>Chọn món & Size</label>
            <select
              value={previewParams.recipeId}
              onChange={(e) =>
                setPreviewParams((p) => ({ ...p, recipeId: e.target.value }))
              }
            >
              {recipes.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.drinkName} — Size {r.size}
                  {r.cupVolumeMl > 0 ? ` (${r.cupVolumeMl}ml)` : ""}
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Mức đường khách chọn</label>
            <select
              value={previewParams.sugarLevel}
              onChange={(e) =>
                setPreviewParams((p) => ({ ...p, sugarLevel: e.target.value }))
              }
            >
              <option value="100%">100% Đường</option>
              <option value="70%">70% Đường</option>
              <option value="50%">50% Đường</option>
              <option value="30%">30% Đường</option>
              <option value="0%">0% Đường</option>
            </select>
          </div>
          <div className="form-group">
            <label>Số lượng ly</label>
            <input
              type="number"
              min="1"
              max="100"
              value={previewParams.quantity}
              onChange={(e) =>
                setPreviewParams((p) => ({
                  ...p,
                  quantity: Math.max(1, Number(e.target.value || 1)),
                }))
              }
            />
          </div>
        </div>

        {previewLoading ? (
          <div className="info-box">Đang tính định lượng...</div>
        ) : previewData ? (
          <div
            style={{
              marginTop: "12px",
              padding: "12px 14px",
              background: "#f8fafc",
              borderRadius: "10px",
              border: "1px solid #e2e8f0",
            }}
          >
            <div style={{ marginBottom: "8px", fontSize: "0.9rem" }}>
              <strong>{previewData.drinkName}</strong> · Size{" "}
              <strong>{previewData.resolvedSize}</strong> · Đường áp dụng:{" "}
              <strong>{previewData.effectiveSugarLevel}</strong> · Quy tắc:{" "}
              <span>
                {SUGAR_RULE_LABELS[previewData.sugarRuleType] || previewData.sugarRuleType}
              </span>
              {previewData.cupCode && (
                <span>
                  {" "}
                  · Bao bì: <strong>{previewData.quantity} ly ({previewData.cupCode})</strong>
                </span>
              )}
            </div>
            <div style={{ display: "flex", flexWrap: "wrap", gap: "8px" }}>
              {previewData.ingredients.map((line, idx) => (
                <span
                  key={`${line.ingredientCode}-${idx}`}
                  style={{
                    padding: "6px 10px",
                    borderRadius: "8px",
                    background: line.totalQuantity > 0 ? "#eff6ff" : "#f1f5f9",
                    border: "1px solid #bfdbfe",
                    fontSize: "0.84rem",
                  }}
                >
                  <strong>{line.ingredientName}</strong>: {line.adjustedQuantity}{" "}
                  {line.unit}/ly →{" "}
                  <strong style={{ color: "#1d4ed8" }}>
                    {line.totalQuantity} {line.unit}
                  </strong>
                </span>
              ))}
            </div>
          </div>
        ) : null}
      </div>

      <div className="admin-card">
        <div className="admin-card-head">
          <h2>{editingId ? "✏️ Sửa Công thức" : "➕ Thêm Công thức pha chế"}</h2>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="admin-form-grid">
            <div className="form-group">
              <label>Tên món / Topping *</label>
              <input
                type="text"
                placeholder="VD: Trà Sữa Lài Lục Bảo"
                value={form.drinkName}
                onChange={(e) => setForm({ ...form, drinkName: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Nhóm công thức *</label>
              <input
                type="text"
                placeholder="VD: Trà Sữa Quá Đậm Trà"
                value={form.categoryGroup}
                onChange={(e) => setForm({ ...form, categoryGroup: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Size ly *</label>
              <select
                value={form.size}
                onChange={(e) => handleSizeChange(e.target.value)}
              >
                <option value="L">L (700ml)</option>
                <option value="XL">XL (1000ml)</option>
                <option value="2XL">2XL (1300ml)</option>
                <option value="ALL">ALL (Topping mọi size)</option>
              </select>
            </div>
            <div className="form-group">
              <label>Thể tích ly (ml)</label>
              <input
                type="number"
                min="0"
                value={form.cupVolumeMl}
                onChange={(e) => setForm({ ...form, cupVolumeMl: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Quy tắc giảm đường</label>
              <select
                value={form.sugarRuleType}
                onChange={(e) => setForm({ ...form, sugarRuleType: e.target.value })}
              >
                <option value="TEA_TOP_UP">Trà sữa: giảm trà sữa, bù cốt trà</option>
                <option value="SYRUP_REDUCTION">Giảm trực tiếp đường / bum</option>
                <option value="TARO_MILK">Sữa tươi khoai môn (giảm 1/2)</option>
                <option value="NONE">Không gia giảm đường</option>
              </select>
            </div>
            <div className="form-group">
              <label>Ghi chú pha chế</label>
              <input
                type="text"
                placeholder="VD: Quét sốt quanh thành ly..."
                value={form.note}
                onChange={(e) => setForm({ ...form, note: e.target.value })}
              />
            </div>
          </div>

          <div style={{ marginTop: "14px" }}>
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                marginBottom: "8px",
              }}
            >
              <strong>Danh sách nguyên liệu (ml / g / vá / viên...)</strong>
              <button
                type="button"
                className="btn-secondary btn-sm-pad"
                onClick={addLine}
              >
                + Thêm dòng nguyên liệu
              </button>
            </div>

            {form.ingredients.map((line, idx) => (
              <div
                key={idx}
                style={{
                  display: "grid",
                  gridTemplateColumns: "2fr 1fr 1fr auto auto",
                  gap: "8px",
                  alignItems: "center",
                  marginBottom: "8px",
                }}
              >
                <select
                  value={line.ingredientId}
                  onChange={(e) => updateLine(idx, "ingredientId", e.target.value)}
                  required
                >
                  <option value="">-- Chọn nguyên liệu --</option>
                  {ingredients.map((ing) => (
                    <option key={ing.id} value={ing.id}>
                      {ing.name} ({ing.unit}) [{ing.code}]
                    </option>
                  ))}
                </select>
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  placeholder="Số lượng"
                  value={line.quantity}
                  onChange={(e) => updateLine(idx, "quantity", e.target.value)}
                  required
                />
                <select
                  value={line.role}
                  onChange={(e) => updateLine(idx, "role", e.target.value)}
                >
                  <option value="BASE">Nền (BASE)</option>
                  <option value="TEA">Cốt trà (TEA)</option>
                  <option value="SWEETENER">Đường (SWEETENER)</option>
                  <option value="FLAVOR">Mứt / Sốt / Syrup</option>
                  <option value="TOPPING">Topping</option>
                </select>
                <label style={{ fontSize: "0.82rem", whiteSpace: "nowrap" }}>
                  <input
                    type="checkbox"
                    checked={Boolean(line.sugarSensitive)}
                    onChange={(e) =>
                      updateLine(idx, "sugarSensitive", e.target.checked)
                    }
                  />{" "}
                  Giảm theo đường
                </label>
                <button
                  type="button"
                  className="btn-secondary btn-sm-pad"
                  onClick={() => removeLine(idx)}
                >
                  ✕
                </button>
              </div>
            ))}
          </div>

          <div className="admin-form-actions" style={{ marginTop: "12px" }}>
            <button type="submit" className="btn-primary" disabled={submitting}>
              {submitting ? "Đang lưu..." : editingId ? "Lưu thay đổi" : "Thêm công thức"}
            </button>
            {editingId && (
              <button
                type="button"
                className="btn-secondary"
                onClick={() => {
                  setEditingId(null);
                  setForm(EMPTY_FORM);
                }}
              >
                Hủy chỉnh sửa
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="admin-card">
        <div className="admin-card-head" style={{ flexWrap: "wrap", gap: "10px" }}>
          <h2>📖 Bảng Định lượng & Công thức ({filtered.length})</h2>
          <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
            <input
              type="text"
              className="admin-search-input"
              placeholder="🔍 Tìm tên món..."
              value={searchQ}
              onChange={(e) => setSearchQ(e.target.value)}
            />
            <select
              value={filterGroup}
              onChange={(e) => setFilterGroup(e.target.value)}
              style={{ padding: "6px 10px", borderRadius: "8px", border: "1px solid #cbd5e1" }}
            >
              <option value="">Tất cả nhóm</option>
              {groups.map((g) => (
                <option key={g} value={g}>
                  {g}
                </option>
              ))}
            </select>
            <div className="table-filter-pills">
              {["", "L", "XL", "2XL", "ALL"].map((sz) => (
                <button
                  key={sz || "ALL_SZ"}
                  type="button"
                  className={`filter-pill ${filterSize === sz ? "active" : ""}`}
                  onClick={() => setFilterSize(sz)}
                >
                  {sz === "" ? "Mọi size" : sz}
                </button>
              ))}
            </div>
          </div>
        </div>

        {loading ? (
          <div className="info-box">Đang tải danh sách công thức...</div>
        ) : (
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Tên món</th>
                  <th>Nhóm</th>
                  <th>Size</th>
                  <th>Định lượng nguyên liệu</th>
                  <th>Quy tắc đường</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan="6" style={{ textAlign: "center" }}>
                      Không có công thức phù hợp
                    </td>
                  </tr>
                ) : (
                  filtered.map((r) => (
                    <tr key={r.id}>
                      <td>
                        <strong>{r.drinkName}</strong>
                        {r.note && (
                          <div style={{ fontSize: "0.78rem", color: "#64748b" }}>
                            {r.note}
                          </div>
                        )}
                      </td>
                      <td>{r.categoryGroup}</td>
                      <td>
                        <strong>{r.size}</strong>
                        {r.cupVolumeMl > 0 && (
                          <div style={{ fontSize: "0.76rem", color: "#64748b" }}>
                            {r.cupVolumeMl}ml
                          </div>
                        )}
                      </td>
                      <td>
                        <div style={{ display: "flex", flexWrap: "wrap", gap: "4px" }}>
                          {(r.ingredients || []).map((l) => (
                            <span
                              key={l.id}
                              style={{
                                fontSize: "0.78rem",
                                padding: "2px 7px",
                                borderRadius: "6px",
                                background: l.sugarSensitive ? "#fef3c7" : "#f1f5f9",
                                border: "1px solid #e2e8f0",
                              }}
                            >
                              {l.ingredientName}: <strong>{l.quantity}</strong> {l.unit}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td style={{ fontSize: "0.8rem" }}>
                        {r.sugarRuleType} ({r.defaultSugarLevel})
                      </td>
                      <td>
                        <div style={{ display: "flex", gap: "6px", flexWrap: "wrap" }}>
                          <button
                            type="button"
                            className="btn-secondary btn-sm-pad"
                            onClick={() =>
                              setPreviewParams((p) => ({ ...p, recipeId: String(r.id) }))
                            }
                          >
                            🔬 Thử
                          </button>
                          <button
                            type="button"
                            className="btn-secondary btn-sm-pad"
                            onClick={() => startEdit(r)}
                          >
                            ✏️ Sửa
                          </button>
                          <button
                            type="button"
                            className="btn-secondary btn-sm-pad"
                            onClick={() => handleDelete(r.id, r.drinkName, r.size)}
                          >
                            🗑️ Xóa
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
