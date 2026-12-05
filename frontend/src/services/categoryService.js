import { menuApi } from "./api";

export const categoryService = {
  getAll: async () => {
    const response = await menuApi.get("/categories");
    return response.data;
  },
  getById: async (id) => {
    const response = await menuApi.get(`/categories/${id}`);
    return response.data;
  },
};
