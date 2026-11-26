import axiosInstance from './axiosInstance';
import type {
  ApiResponse,
  CartItemRequest,
  CartItemUpdateRequest,
  CartResponse,
} from '../types/api';

export const cartApi = {
  getCart: async (): Promise<ApiResponse<CartResponse>> => {
    const response = await axiosInstance.get<ApiResponse<CartResponse>>('/api/cart');
    return response.data;
  },

  addToCart: async (data: CartItemRequest): Promise<ApiResponse<CartResponse>> => {
    const response = await axiosInstance.post<ApiResponse<CartResponse>>(
      '/api/cart/items',
      data
    );
    return response.data;
  },

  updateCartItem: async (
    cartItemGuid: string,
    data: CartItemUpdateRequest
  ): Promise<ApiResponse<CartResponse>> => {
    const response = await axiosInstance.put<ApiResponse<CartResponse>>(
      `/api/cart/items/${cartItemGuid}`,
      data
    );
    return response.data;
  },

  removeCartItem: async (cartItemGuid: string): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.delete<ApiResponse<null>>(
      `/api/cart/items/${cartItemGuid}`
    );
    return response.data;
  },

  clearCart: async (): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.delete<ApiResponse<null>>('/api/cart');
    return response.data;
  },
};
