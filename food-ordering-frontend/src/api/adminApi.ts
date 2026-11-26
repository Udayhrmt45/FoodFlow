import axiosInstance from './axiosInstance';
import type {
  ApiResponse,
  FoodCategoryRequest,
  FoodCategoryResponse,
  RestaurantResponse,
} from '../types/api';

export const adminApi = {
  // Admin Food Categories
  createAdminFoodCategory: async (
    data: FoodCategoryRequest
  ): Promise<ApiResponse<FoodCategoryResponse>> => {
    const response = await axiosInstance.post<ApiResponse<FoodCategoryResponse>>(
      '/api/admin/food-categories',
      data
    );
    return response.data;
  },

  getAllAdminFoodCategories: async (): Promise<ApiResponse<FoodCategoryResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<FoodCategoryResponse[]>>(
      '/api/admin/food-categories'
    );
    return response.data;
  },

  getAdminFoodCategoryById: async (
    categoryGuid: string
  ): Promise<ApiResponse<FoodCategoryResponse>> => {
    const response = await axiosInstance.get<ApiResponse<FoodCategoryResponse>>(
      `/api/admin/food-categories/${categoryGuid}`
    );
    return response.data;
  },

  updateAdminFoodCategory: async (
    categoryGuid: string,
    data: FoodCategoryRequest
  ): Promise<ApiResponse<FoodCategoryResponse>> => {
    const response = await axiosInstance.put<ApiResponse<FoodCategoryResponse>>(
      `/api/admin/food-categories/${categoryGuid}`,
      data
    );
    return response.data;
  },

  deleteAdminFoodCategory: async (categoryGuid: string): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.delete<ApiResponse<null>>(
      `/api/admin/food-categories/${categoryGuid}`
    );
    return response.data;
  },

  // Admin Restaurants
  getAdminRestaurants: async (): Promise<ApiResponse<RestaurantResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantResponse[]>>(
      '/api/admin/restaurants'
    );
    return response.data;
  },

  approveRestaurant: async (
    restaurantGuid: string
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.patch<ApiResponse<RestaurantResponse>>(
      `/api/admin/restaurants/${restaurantGuid}/approve`
    );
    return response.data;
  },

  activateRestaurant: async (
    restaurantGuid: string
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.patch<ApiResponse<RestaurantResponse>>(
      `/api/admin/restaurants/${restaurantGuid}/activate`
    );
    return response.data;
  },

  deactivateRestaurant: async (
    restaurantGuid: string
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.patch<ApiResponse<RestaurantResponse>>(
      `/api/admin/restaurants/${restaurantGuid}/deactivate`
    );
    return response.data;
  },
};
