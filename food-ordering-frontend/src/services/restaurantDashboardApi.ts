import axiosInstance from '../api/axiosInstance';
import type { ApiResponse, RestaurantDashboardSummary } from '../types/api';

export const restaurantDashboardApi = {
  getDashboardSummary: async (): Promise<ApiResponse<RestaurantDashboardSummary>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantDashboardSummary>>(
      '/api/restaurants/dashboard'
    );
    return response.data;
  },
};

export default restaurantDashboardApi;
