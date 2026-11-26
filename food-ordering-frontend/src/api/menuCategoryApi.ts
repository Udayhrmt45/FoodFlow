import axiosInstance from './axiosInstance';
import type { ApiResponse, MenuCategoryRequest, MenuCategoryResponse } from '../types/api';

export const menuCategoryApi = {
  createMenuCategory: async (
    data: MenuCategoryRequest
  ): Promise<ApiResponse<MenuCategoryResponse>> => {
    const response = await axiosInstance.post<ApiResponse<MenuCategoryResponse>>(
      '/api/menu-categories',
      data
    );
    return response.data;
  },

  getMenuCategoryByGuid: async (
    menuCategoryGuid: string
  ): Promise<ApiResponse<MenuCategoryResponse>> => {
    const response = await axiosInstance.get<ApiResponse<MenuCategoryResponse>>(
      `/api/menu-categories/${menuCategoryGuid}`
    );
    return response.data;
  },

  getMenuCategoriesByMenuGuid: async (
    menuGuid: string
  ): Promise<ApiResponse<MenuCategoryResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<MenuCategoryResponse[]>>(
      `/api/menu-categories/menu/${menuGuid}`
    );
    return response.data;
  },

  getAllMenuCategories: async (): Promise<ApiResponse<MenuCategoryResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<MenuCategoryResponse[]>>(
      '/api/menu-categories'
    );
    return response.data;
  },

  updateMenuCategory: async (
    menuCategoryGuid: string,
    data: MenuCategoryRequest
  ): Promise<ApiResponse<MenuCategoryResponse>> => {
    const response = await axiosInstance.put<ApiResponse<MenuCategoryResponse>>(
      `/api/menu-categories/${menuCategoryGuid}`,
      data
    );
    return response.data;
  },

  updateMenuCategoryStatus: async (
    menuCategoryGuid: string,
    isActive: boolean
  ): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.patch<ApiResponse<null>>(
      `/api/menu-categories/${menuCategoryGuid}/status`,
      null,
      { params: { isActive } }
    );
    return response.data;
  },
};
