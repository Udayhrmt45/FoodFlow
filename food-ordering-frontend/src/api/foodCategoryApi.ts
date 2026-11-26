import axiosInstance from './axiosInstance';
import type { ApiResponse, FoodCategoryResponse, RestaurantResponse } from '../types/api';

export const foodCategoryApi = {
  getAllFoodCategories: async (): Promise<ApiResponse<FoodCategoryResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<FoodCategoryResponse[]>>(
      '/api/food-categories'
    );
    return response.data;
  },

  getRestaurantsByFoodCategory: async (
    categoryGuid: string
  ): Promise<ApiResponse<RestaurantResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantResponse[]>>(
      `/api/food-categories/${categoryGuid}/restaurants`
    );
    return response.data;
  },
};
