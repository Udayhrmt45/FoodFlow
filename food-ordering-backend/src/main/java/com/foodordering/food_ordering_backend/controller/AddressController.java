package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateAddressRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.AddressResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AddressService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponse> createAddress(
            @Valid @RequestBody CreateAddressRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        AddressResponse response = addressService.createAddress(request, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Address created successfully",
                response
        );
    }

    @GetMapping("/{addressGuid}")
    public ApiResponse<AddressResponse> getAddressByGuid(
            @PathVariable String addressGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        AddressResponse response = addressService.getAddressByGuid(addressGuid, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Address fetched successfully",
                response
        );
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> getAddresses(
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        List<AddressResponse> response = addressService.getAddressesByUserId(authenticatedUser);

        return new ApiResponse<>(
                true,
                "Addresses fetched successfully",
                response
        );
    }

    @PutMapping("/{addressGuid}")
    public ApiResponse<AddressResponse> updateAddress(
            @PathVariable String addressGuid,
            @Valid @RequestBody UpdateAddressRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        AddressResponse response = addressService.updateAddress(addressGuid, request, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Address updated successfully",
                response
        );
    }

    @PatchMapping("/{addressGuid}/status")
    public ApiResponse<Void> updateAddressStatus(
            @PathVariable String addressGuid,
            @RequestParam Boolean isActive,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        addressService.updateAddressStatus(addressGuid, isActive, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Address status updated successfully",
                null
        );
    }

    @DeleteMapping("/{addressGuid}")
    public ApiResponse<Void> deleteAddress(
            @PathVariable String addressGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        addressService.deleteAddress(addressGuid, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Address deleted successfully",
                null
        );
    }
}
