import { inventoryApi } from "./api";

export const inventoryService = {
  getAll: async () => {
    const response = await inventoryApi.get("/ingredients");
    return response.data;
  },
  getLowStock: async () => {
    const response = await inventoryApi.get("/ingredients/low-stock");
    return response.data;
  },
  searchByName: async (name) => {
    const response = await inventoryApi.get("/ingredients/search", {
      params: { name },
    });
    return response.data;
  },
  filter: async (params) => {
    const response = await inventoryApi.get("/ingredients/filter", { params });
    return response.data;
  },
  getTransactions: async () => {
    const response = await inventoryApi.get("/ingredients/transactions");
    return response.data;
  },
  create: async (data) => {
    const response = await inventoryApi.post("/ingredients", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await inventoryApi.put(`/ingredients/${id}`, data);
    return response.data;
  },
  adjustStock: async (id, data) => {
    const response = await inventoryApi.post(`/ingredients/${id}/movement`, data);
    return response.data;
  },
  remove: async (id) => {
    await inventoryApi.delete(`/ingredients/${id}`);
  },
  triggerAlertCheck: async () => {
    const response = await inventoryApi.post("/ingredients/check-alerts");
    return response.data;
  },
};

export const recipeService = {
  getAll: async (params = {}) => {
    const response = await inventoryApi.get("/recipes", { params });
    return response.data;
  },
  getGroups: async () => {
    const response = await inventoryApi.get("/recipes/groups");
    return response.data;
  },
  getById: async (id) => {
    const response = await inventoryApi.get(`/recipes/${id}`);
    return response.data;
  },
  preview: async (params) => {
    const response = await inventoryApi.get("/recipes/preview", { params });
    return response.data;
  },
  create: async (data) => {
    const response = await inventoryApi.post("/recipes", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await inventoryApi.put(`/recipes/${id}`, data);
    return response.data;
  },
  remove: async (id) => {
    await inventoryApi.delete(`/recipes/${id}`);
  },
};
