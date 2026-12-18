import { inventoryApi, orderApi, paymentApi } from "./api";

export const reservationService = {
  getAll: async () => (await orderApi.get("/reservations")).data,
  create: async (data) => (await orderApi.post("/reservations", data)).data,
  seat: async (id) => (await orderApi.put(`/reservations/${id}/seat`)).data,
  cancel: async (id) => (await orderApi.put(`/reservations/${id}/cancel`)).data,
  remove: async (id) => (await orderApi.delete(`/reservations/${id}`)).data,
};

export const shiftService = {
  getAll: async () => (await orderApi.get("/shifts")).data,
  getCurrent: async () => (await orderApi.get("/shifts/current")).data,
  open: async (data) => (await orderApi.post("/shifts/open", data)).data,
  close: async (id, data) => (await orderApi.post(`/shifts/${id}/close`, data)).data,
  getDailyReport: async (id) => (await orderApi.get(`/shifts/${id}/daily-report`)).data,
};

export const qrOrderService = {
  getTokens: async () => (await orderApi.get("/qr/tokens")).data,
  regenerateToken: async (tableNumber) =>
    (await orderApi.post(`/qr/tables/${tableNumber}/token`)).data,
  getOrders: async (status) =>
    (
      await orderApi.get("/qr/orders", {
        params: status ? { status } : {},
      })
    ).data,
  approveOrder: async (id) => (await orderApi.post(`/qr/orders/${id}/approve`)).data,
  rejectOrder: async (id) => (await orderApi.post(`/qr/orders/${id}/reject`)).data,
  validateGuestToken: async (token) => (await orderApi.get(`/guest/qr/${token}`)).data,
  submitGuestOrder: async (token, data) =>
    (await orderApi.post(`/guest/qr/${token}/orders`, data)).data,
};

export const supplierService = {
  getAll: async () => (await inventoryApi.get("/suppliers")).data,
  create: async (data) => (await inventoryApi.post("/suppliers", data)).data,
  update: async (id, data) => (await inventoryApi.put(`/suppliers/${id}`, data)).data,
  remove: async (id) => (await inventoryApi.delete(`/suppliers/${id}`)).data,
};

export const expenseService = {
  getAll: async () => (await inventoryApi.get("/expenses")).data,
  create: async (data) => (await inventoryApi.post("/expenses", data)).data,
};

export const promotionService = {
  getAll: async () => (await paymentApi.get("/promotions")).data,
  validate: async (code, subtotal) =>
    (
      await paymentApi.get("/promotions/validate", {
        params: { code, subtotal },
      })
    ).data,
  create: async (data) => (await paymentApi.post("/promotions", data)).data,
  update: async (id, data) => (await paymentApi.put(`/promotions/${id}`, data)).data,
  toggle: async (id) => (await paymentApi.patch(`/promotions/${id}/toggle`)).data,
  remove: async (id) => (await paymentApi.delete(`/promotions/${id}`)).data,
};

export const customerService = {
  getAll: async (keyword) =>
    (
      await paymentApi.get("/customers", {
        params: keyword ? { keyword } : {},
      })
    ).data,
  create: async (data) => (await paymentApi.post("/customers", data)).data,
  update: async (id, data) => (await paymentApi.put(`/customers/${id}`, data)).data,
  getLoyalty: async (id) => (await paymentApi.get(`/customers/${id}/loyalty`)).data,
  redeemPoints: async (id, data) =>
    (await paymentApi.post(`/customers/${id}/loyalty/redeem`, data)).data,
  redeemReward: async (id, rewardId) =>
    (await paymentApi.post(`/customers/${id}/loyalty/redeem-reward`, { rewardId })).data,
  getRewards: async () => (await paymentApi.get("/rewards")).data,
  createReward: async (data) => (await paymentApi.post("/rewards", data)).data,
  getRecentEntries: async () => (await paymentApi.get("/loyalty/entries")).data,
};
