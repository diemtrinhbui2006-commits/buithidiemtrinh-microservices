import { paymentApi } from "./api";

export const paymentService = {
  getAll: async (status) => {
    const response = await paymentApi.get("/payments", {
      params: status ? { status } : {},
    });
    return response.data;
  },
  filter: async (params) => {
    const response = await paymentApi.get("/payments/filter", { params });
    return response.data;
  },
  getSummary: async () => {
    const response = await paymentApi.get("/payments/summary");
    return response.data;
  },
  getByOrderId: async (orderId) => {
    const response = await paymentApi.get(`/payments/order/${orderId}`);
    return response.data;
  },
  create: async (data) => {
    const response = await paymentApi.post("/payments", data);
    return response.data;
  },
  refund: async (id, note) => {
    const response = await paymentApi.put(`/payments/${id}/refund`, { note });
    return response.data;
  },
};
