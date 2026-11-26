import axiosInstance from './axiosInstance';
import type { ApiResponse, FoodItemRequest, FoodItemResponse } from '../types/api';

export const foodItemApi = {
  createFoodItem: async (
    data: FoodItemRequest
  ): Promise<ApiResponse<FoodItemResponse>> => {
    const response = await axiosInstance.post<ApiResponse<FoodItemResponse>>(
      '/api/food-items',
      data
    );
    return response.data;
  },

  getFoodItemByGuid: async (
    foodItemGuid: string
  ): Promise<ApiResponse<FoodItemResponse>> => {
    const response = await axiosInstance.get<ApiResponse<FoodItemResponse>>(
      `/api/food-items/${foodItemGuid}`
    );
    return response.data;
  },

  getFoodItemsByMenuCategoryGuid: async (
    menuCategoryGuid: string
  ): Promise<ApiResponse<FoodItemResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<FoodItemResponse[]>>(
      `/api/food-items/category/${menuCategoryGuid}`
    );
    return response.data;
  },

  getAllFoodItems: async (): Promise<ApiResponse<FoodItemResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<FoodItemResponse[]>>(
      '/api/food-items'
    );
    return response.data;
  },

  updateFoodItem: async (
    foodItemGuid: string,
    data: FoodItemRequest
  ): Promise<ApiResponse<FoodItemResponse>> => {
    const response = await axiosInstance.put<ApiResponse<FoodItemResponse>>(
      `/api/food-items/${foodItemGuid}`,
      data
    );
    return response.data;
  },

  updateFoodItemStatus: async (
    foodItemGuid: string,
    isActive: boolean
  ): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.patch<ApiResponse<null>>(
      `/api/food-items/${foodItemGuid}/status`,
      null,
      { params: { isActive } }
    );
    return response.data;
  },
};
