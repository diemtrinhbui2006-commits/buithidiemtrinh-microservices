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
};
