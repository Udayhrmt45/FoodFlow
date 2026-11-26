import axiosInstance from './axiosInstance';
import type { ApiResponse, LoginRequest, LoginResponse } from '../types/api';

export const authApi = {
  login: async (credentials: LoginRequest): Promise<ApiResponse<LoginResponse>> => {
    const response = await axiosInstance.post<ApiResponse<LoginResponse>>(
      '/api/auth/login',
      credentials
    );
    return response.data;
  },

  logout: async (): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.post<ApiResponse<null>>('/api/auth/logout');
    return response.data;
  },
};
