const SIZE_DELTAS = {
  S: -5000,
  M: -4000,
  L: 0,
  XL: 8000,
  "2XL": 15000,
  XXL: 15000,
  ALL: 0,
};

export const SIZE_OPTIONS = [
  { code: "M", label: "M (500ml)", shortLabel: "M (-4k)" },
  { code: "L", label: "L (700ml)", shortLabel: "L (Chuẩn)" },
  { code: "XL", label: "XL (1000ml)", shortLabel: "XL (+8k)" },
  { code: "2XL", label: "2XL (1300ml)", shortLabel: "2XL (+15k)" },
];

export function isToppingCategory(categoryName) {
  return String(categoryName || "")
    .toLowerCase()
    .includes("topping");
}

export function computeSizePrice(basePrice, size = "L", categoryName = "") {
  const base = Number(basePrice || 0);
  if (base <= 0 || isToppingCategory(categoryName)) {
    return base;
  }
  const norm = String(size || "L").trim().toUpperCase();
  const delta = SIZE_DELTAS[norm] ?? 0;
  const adjusted = base + delta;
  if (delta < 0 && base >= 10000) {
    return Math.max(10000, adjusted);
  }
  return Math.max(0, adjusted);
}

export function getSizePriceTable(basePrice, categoryName = "") {
  return SIZE_OPTIONS.map((opt) => ({
    ...opt,
    price: computeSizePrice(basePrice, opt.code, categoryName),
  }));
}
