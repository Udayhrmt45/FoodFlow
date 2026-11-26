package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.response.AddressResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.List;

public interface AddressService {

    AddressResponse createAddress(CreateAddressRequest request, AuthenticatedUser authenticatedUser);

    AddressResponse getAddressByGuid(String addressGuid, AuthenticatedUser authenticatedUser);

    List<AddressResponse> getAddressesByUserId(AuthenticatedUser authenticatedUser);

    AddressResponse updateAddress(String addressGuid, UpdateAddressRequest request, AuthenticatedUser authenticatedUser);

    void updateAddressStatus(String addressGuid, Boolean isActive, AuthenticatedUser authenticatedUser);

    void deleteAddress(String addressGuid, AuthenticatedUser authenticatedUser);
}
