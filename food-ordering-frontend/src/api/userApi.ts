import axiosInstance from './axiosInstance';
import type {
  ApiResponse,
  UserRegisterRequest,
  UserResponse,
  UserUpdateRequest,
} from '../types/api';

export const userApi = {
  registerUser: async (data: UserRegisterRequest): Promise<ApiResponse<UserResponse>> => {
    const response = await axiosInstance.post<ApiResponse<UserResponse>>(
      '/api/users/register',
      data
    );
    return response.data;
  },

  registerRestaurantOwner: async (data: UserRegisterRequest): Promise<ApiResponse<UserResponse>> => {
    const response = await axiosInstance.post<ApiResponse<UserResponse>>(
      '/api/users/register/restaurant-owner',
      data
    );
    return response.data;
  },

  getUserByGuid: async (userGuid: string): Promise<ApiResponse<UserResponse>> => {
    const response = await axiosInstance.get<ApiResponse<UserResponse>>(
      `/api/users/${userGuid}`
    );
    return response.data;
  },

  getMe: async (): Promise<ApiResponse<UserResponse>> => {
    const response = await axiosInstance.get<ApiResponse<UserResponse>>('/api/users/me');
    return response.data;
  },

  updateUser: async (
    userGuid: string,
    data: UserUpdateRequest
  ): Promise<ApiResponse<UserResponse>> => {
    const response = await axiosInstance.put<ApiResponse<UserResponse>>(
      `/api/users/${userGuid}`,
      data
    );
    return response.data;
  },
};
