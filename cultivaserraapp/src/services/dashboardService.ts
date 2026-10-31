import { api } from "./api";
import type { Dashboard } from "../types/domain";

export const dashboardService = {
  async obter() {
    const { data } = await api.get<Dashboard>("/dashboard");
    return data;
  },
};
