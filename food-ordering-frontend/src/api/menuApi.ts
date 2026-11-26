import axiosInstance from './axiosInstance';
import type { ApiResponse, MenuRequest, MenuResponse } from '../types/api';

export const menuApi = {
  createMenu: async (data: MenuRequest): Promise<ApiResponse<MenuResponse>> => {
    const response = await axiosInstance.post<ApiResponse<MenuResponse>>('/api/menus', data);
    return response.data;
  },

  getMenuByGuid: async (menuGuid: string): Promise<ApiResponse<MenuResponse>> => {
    const response = await axiosInstance.get<ApiResponse<MenuResponse>>(
      `/api/menus/${menuGuid}`
    );
    return response.data;
  },

  getMenuByRestaurantGuid: async (
    restaurantGuid: string
  ): Promise<ApiResponse<MenuResponse>> => {
    const response = await axiosInstance.get<ApiResponse<MenuResponse>>(
      `/api/menus/restaurant/${restaurantGuid}`
    );
    return response.data;
  },

  getAllMenus: async (): Promise<ApiResponse<MenuResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<MenuResponse[]>>('/api/menus');
    return response.data;
  },

  updateMenu: async (
    menuGuid: string,
    data: MenuRequest
  ): Promise<ApiResponse<MenuResponse>> => {
    const response = await axiosInstance.put<ApiResponse<MenuResponse>>(
      `/api/menus/${menuGuid}`,
      data
    );
    return response.data;
  },

  updateMenuStatus: async (
    menuGuid: string,
    isActive: boolean
  ): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.patch<ApiResponse<null>>(
      `/api/menus/${menuGuid}/status`,
      null,
      { params: { isActive } }
    );
    return response.data;
  },
};
