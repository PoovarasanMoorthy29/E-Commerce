package com.shopsphere.service;

import com.shopsphere.model.Address;
import java.util.List;

public interface AddressService {
    Address addAddress(Address address);
    Address getAddressById(Long id);
    List<Address> getUserAddresses(Long userId);
    boolean updateAddress(Address address);
    boolean deleteAddress(Long userId, Long addressId);
    boolean setDefaultAddress(Long userId, Long addressId);
}
