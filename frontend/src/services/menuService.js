import { menuApi } from "./api";

export const menuService = {
  getAll: async () => {
    const response = await menuApi.get("/menu-items");
    return response.data;
  },
  getById: async (id) => {
    const response = await menuApi.get(`/menu-items/${id}`);
    return response.data;
  },
  getByCategory: async (categoryId) => {
    const response = await menuApi.get(`/menu-items/category/${categoryId}`);
    return response.data;
  },
  searchByName: async (name) => {
    const response = await menuApi.get("/menu-items/search", {
      params: { name },
    });
    return response.data;
  },
  create: async (data) => {
    const response = await menuApi.post("/menu-items", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await menuApi.put(`/menu-items/${id}`, data);
    return response.data;
  },
  remove: async (id) => {
    await menuApi.delete(`/menu-items/${id}`);
  },
  triggerAlertCheck: async () => {
    const response = await menuApi.post("/menu-items/check-alerts");
    return response.data;
  },
  uploadImage: async (file) => {
    const formData = new FormData();
    formData.append("file", file);
    const response = await menuApi.post("/menu-items/upload-image", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return response.data;
  },
};
