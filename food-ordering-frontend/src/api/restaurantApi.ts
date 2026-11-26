import axiosInstance from './axiosInstance';
import type {
  ApiResponse,
  RestaurantRequest,
  RestaurantResponse,
  RestaurantDashboardSummary,
} from '../types/api';

export const restaurantApi = {
  createRestaurant: async (
    data: RestaurantRequest
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.post<ApiResponse<RestaurantResponse>>(
      '/api/restaurants',
      data
    );
    return response.data;
  },

  getRestaurantByGuid: async (
    restaurantGuid: string
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantResponse>>(
      `/api/restaurants/${restaurantGuid}`
    );
    return response.data;
  },

  getAllRestaurants: async (params?: {
    city?: string;
    foodCategoryGuid?: string;
    search?: string;
  }): Promise<ApiResponse<RestaurantResponse[]>> => {
    const cleanParams: {
      city?: string;
      foodCategoryGuid?: string;
      search?: string;
    } = {};

    if (params?.city?.trim()) {
      cleanParams.city = params.city.trim();
    }
    if (params?.foodCategoryGuid?.trim()) {
      cleanParams.foodCategoryGuid = params.foodCategoryGuid.trim();
    }
    if (params?.search?.trim()) {
      cleanParams.search = params.search.trim();
    }

    const response = await axiosInstance.get<ApiResponse<RestaurantResponse[]>>(
      '/api/restaurants',
      { params: Object.keys(cleanParams).length > 0 ? cleanParams : undefined }
    );
    return response.data;
  },

  getRestaurantsByCity: async (
    city: string
  ): Promise<ApiResponse<RestaurantResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantResponse[]>>(
      `/api/restaurants/city/${encodeURIComponent(city)}`
    );
    return response.data;
  },

  updateRestaurant: async (
    restaurantGuid: string,
    data: RestaurantRequest
  ): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.put<ApiResponse<RestaurantResponse>>(
      `/api/restaurants/${restaurantGuid}`,
      data
    );
    return response.data;
  },

  updateRestaurantStatus: async (
    restaurantGuid: string,
    isActive: boolean
  ): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.patch<ApiResponse<null>>(
      `/api/restaurants/${restaurantGuid}/status`,
      null,
      { params: { isActive } }
    );
    return response.data;
  },

  getMyRestaurant: async (): Promise<ApiResponse<RestaurantResponse>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantResponse>>(
      '/api/restaurants/me'
    );
    return response.data;
  },

  getDashboardSummary: async (): Promise<ApiResponse<RestaurantDashboardSummary>> => {
    const response = await axiosInstance.get<ApiResponse<RestaurantDashboardSummary>>(
      '/api/restaurants/dashboard'
    );
    return response.data;
  },
};

