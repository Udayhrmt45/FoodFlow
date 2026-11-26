package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.response.AddressResponse;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Address;
import com.foodordering.food_ordering_backend.repo.AddressStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AddressService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class AddressServiceImpl implements AddressService {

    private final AddressStore addressStore;

    public AddressServiceImpl(AddressStore addressStore) {
        this.addressStore = addressStore;
    }

    @Override
    public AddressResponse createAddress(CreateAddressRequest request, AuthenticatedUser authenticatedUser) {
        String addressGuid = UUID.randomUUID().toString().replace("-", "");

        Address address = new Address();
        address.setAddressGuid(addressGuid);
        address.setUserId(authenticatedUser.getUserId());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPinCode(request.getPinCode());
        address.setAddressType(request.getAddressType());
        address.setCreatedBy(authenticatedUser.getUserId());
        address.setUpdatedBy(authenticatedUser.getUserId());

        Long addressId = addressStore.createAddress(address);
        address.setAddressId(addressId);

        return convertToResponse(address);
    }

    @Override
    public AddressResponse getAddressByGuid(String addressGuid, AuthenticatedUser authenticatedUser) {
        Address address = addressStore.getAddressByGuid(addressGuid);

        if (address == null || (address.getIsDeleted() != null && address.getIsDeleted())) {
            throw new ResourceNotFoundException("Address not found", "ADDRESS_NOT_FOUND");
        }

        if (!address.getUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only access your own address", "ADDRESS_ACCESS_DENIED");
        }

        return convertToResponse(address);
    }

    @Override
    public List<AddressResponse> getAddressesByUserId(AuthenticatedUser authenticatedUser) {
        List<Address> addresses = addressStore.getAddressesByUserId(authenticatedUser.getUserId());
        List<AddressResponse> responses = new ArrayList<>();

        for (Address address : addresses) {
            if (address.getIsDeleted() != null && address.getIsDeleted()) {
                continue;
            }
            responses.add(convertToResponse(address));
        }

        return responses;
    }

    @Override
    public AddressResponse updateAddress(String addressGuid, UpdateAddressRequest request,
            AuthenticatedUser authenticatedUser) {
        Address existingAddress = addressStore.getAddressByGuid(addressGuid);

        if (existingAddress == null || (existingAddress.getIsDeleted() != null && existingAddress.getIsDeleted())) {
            throw new ResourceNotFoundException("Address not found", "ADDRESS_NOT_FOUND");
        }

        if (!existingAddress.getUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only update your own address", "ADDRESS_ACCESS_DENIED");
        }

        Address address = new Address();
        address.setAddressGuid(addressGuid);
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPinCode(request.getPinCode());
        address.setAddressType(request.getAddressType());
        address.setUpdatedBy(authenticatedUser.getUserId());

        addressStore.updateAddress(address);

        return getAddressByGuid(addressGuid, authenticatedUser);
    }

    @Override
    public void updateAddressStatus(String addressGuid, Boolean isActive, AuthenticatedUser authenticatedUser) {
        Address existingAddress = addressStore.getAddressByGuid(addressGuid);

        if (existingAddress == null || (existingAddress.getIsDeleted() != null && existingAddress.getIsDeleted())) {
            throw new ResourceNotFoundException("Address not found", "ADDRESS_NOT_FOUND");
        }

        if (!existingAddress.getUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only change status of your own address", "ADDRESS_ACCESS_DENIED");
        }

        addressStore.updateAddressStatus(addressGuid, isActive, authenticatedUser.getUserId());
    }

    @Override
    public void deleteAddress(String addressGuid, AuthenticatedUser authenticatedUser) {
        Address existingAddress = addressStore.getAddressByGuid(addressGuid);

        if (existingAddress == null || (existingAddress.getIsDeleted() != null && existingAddress.getIsDeleted())) {
            throw new ResourceNotFoundException("Address not found", "ADDRESS_NOT_FOUND");
        }

        if (!existingAddress.getUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only delete your own address", "ADDRESS_ACCESS_DENIED");
        }

        addressStore.deleteAddress(addressGuid, authenticatedUser.getUserId());
    }

    private AddressResponse convertToResponse(Address address) {
        AddressResponse response = new AddressResponse();
        response.setAddressGuid(address.getAddressGuid());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setLandmark(address.getLandmark());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setPinCode(address.getPinCode());
        response.setAddressType(address.getAddressType());
        response.setIsActive(address.getIsActive());
        return response;
    }
}
