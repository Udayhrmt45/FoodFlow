import axiosInstance from './axiosInstance';
import type { ApiResponse, AddressRequest, AddressResponse } from '../types/api';

export const addressApi = {
  createAddress: async (data: AddressRequest): Promise<ApiResponse<AddressResponse>> => {
    const response = await axiosInstance.post<ApiResponse<AddressResponse>>(
      '/api/addresses',
      data
    );
    return response.data;
  },

  getAddressByGuid: async (addressGuid: string): Promise<ApiResponse<AddressResponse>> => {
    const response = await axiosInstance.get<ApiResponse<AddressResponse>>(
      `/api/addresses/${addressGuid}`
    );
    return response.data;
  },

  getAllAddresses: async (): Promise<ApiResponse<AddressResponse[]>> => {
    const response = await axiosInstance.get<ApiResponse<AddressResponse[]>>('/api/addresses');
    return response.data;
  },

  updateAddress: async (
    addressGuid: string,
    data: AddressRequest
  ): Promise<ApiResponse<AddressResponse>> => {
    const response = await axiosInstance.put<ApiResponse<AddressResponse>>(
      `/api/addresses/${addressGuid}`,
      data
    );
    return response.data;
  },

  updateAddressStatus: async (
    addressGuid: string,
    isActive: boolean
  ): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.patch<ApiResponse<null>>(
      `/api/addresses/${addressGuid}/status`,
      null,
      { params: { isActive } }
    );
    return response.data;
  },

  deleteAddress: async (addressGuid: string): Promise<ApiResponse<null>> => {
    const response = await axiosInstance.delete<ApiResponse<null>>(
      `/api/addresses/${addressGuid}`
    );
    return response.data;
  },
};
