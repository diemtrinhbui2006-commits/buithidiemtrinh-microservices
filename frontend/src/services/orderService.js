import { orderApi } from "./api";

export const orderService = {
  create: async (data) => {
    const response = await orderApi.post("/orders", data);
    return response.data;
  },
  getAll: async () => {
    const response = await orderApi.get("/orders");
    return response.data;
  },
  getById: async (id) => {
    const response = await orderApi.get(`/orders/${id}`);
    return response.data;
  },
  updateStatus: async (id, status) => {
    const response = await orderApi.put(`/orders/${id}/status`, { status });
    return response.data;
  },
  remove: async (id) => {
    await orderApi.delete(`/orders/${id}`);
  },
  triggerPendingAlert: async () => {
    const response = await orderApi.post("/orders/check-pending-alerts");
    return response.data;
  },
  getAlerts: async () => {
    const response = await orderApi.get("/orders/alerts");
    return response.data;
  },
};
