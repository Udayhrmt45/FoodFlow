import axiosInstance from './axiosInstance';
import type { ApiResponse, InvoiceResponse } from '../types/api';

export const invoiceApi = {
  getInvoiceById: async (invoiceGuid: string): Promise<ApiResponse<InvoiceResponse>> => {
    const response = await axiosInstance.get<ApiResponse<InvoiceResponse>>(
      `/api/invoices/${invoiceGuid}`
    );
    return response.data;
  },

  getInvoiceByOrderGuid: async (orderGuid: string): Promise<ApiResponse<InvoiceResponse>> => {
    const response = await axiosInstance.get<ApiResponse<InvoiceResponse>>(
      `/api/invoices/order/${orderGuid}`
    );
    return response.data;
  },
};
