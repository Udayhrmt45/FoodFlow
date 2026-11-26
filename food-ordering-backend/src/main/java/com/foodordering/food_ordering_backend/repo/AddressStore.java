package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Address;

import java.util.List;

public interface AddressStore {

    Long createAddress(Address address);

    Address getAddressByGuid(String addressGuid);

    List<Address> getAddressesByUserId(Long userId);

    void updateAddress(Address address);

    void updateAddressStatus(String addressGuid, Boolean isActive, Long updatedBy);

    void deleteAddress(String addressGuid, Long updatedBy);
}
