import axiosInstance from './axiosInstance';
import type { ApiResponse, PaymentRequest, PaymentResponse } from '../types/api';

export const paymentApi = {
  processPayment: async (data: PaymentRequest): Promise<ApiResponse<PaymentResponse>> => {
    const response = await axiosInstance.post<ApiResponse<PaymentResponse>>(
      '/api/payments',
      data
    );
    return response.data;
  },

  getPaymentById: async (paymentGuid: string): Promise<ApiResponse<PaymentResponse>> => {
    const response = await axiosInstance.get<ApiResponse<PaymentResponse>>(
      `/api/payments/${paymentGuid}`
    );
    return response.data;
  },
};
