import { orderApi } from "./api";

export const tableService = {
  getAll: async () => {
    const response = await orderApi.get("/tables");
    return response.data;
  },
};
