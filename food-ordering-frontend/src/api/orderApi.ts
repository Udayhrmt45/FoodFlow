import axiosInstance from './axiosInstance';
import type { ApiResponse, CheckoutRequest, OrderResponse } from '../types/api';

export const orderApi = {
  checkoutOrder: async (data: CheckoutRequest): Promise<ApiResponse<OrderResponse>> => {
    const response = await axiosInstance.post<ApiResponse<OrderResponse>>(
      '/api/orders/checkout',
      data
    );
    return response.data;
  },

  getCustomerOrders: async (): Promise<ApiResponse<OrderResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<OrderResponse[]>>('/api/orders');
    return response.data;
  },

  getOrderById: async (orderGuid: string): Promise<ApiResponse<OrderResponse>> => {
    const response = await axiosInstance.get<ApiResponse<OrderResponse>>(
      `/api/orders/${orderGuid}`
    );
    return response.data;
  },

  getRestaurantOrders: async (status?: string): Promise<ApiResponse<OrderResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<OrderResponse[]>>(
      '/api/orders/restaurant',
      { params: status ? { status } : undefined }
    );
    return response.data;
  },

  updateOrderStatus: async (
    orderGuid: string,
    status: string
  ): Promise<ApiResponse<OrderResponse>> => {
    const response = await axiosInstance.patch<ApiResponse<OrderResponse>>(
      `/api/orders/${orderGuid}/status`,
      { status }
    );
    return response.data;
  },
};
