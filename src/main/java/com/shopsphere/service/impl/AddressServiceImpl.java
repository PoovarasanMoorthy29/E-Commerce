package com.shopsphere.service.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.AddressDAO;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Address;
import com.shopsphere.service.AddressService;
import com.shopsphere.util.InputValidator;

import java.sql.SQLException;
import java.util.List;

public class AddressServiceImpl implements AddressService {

    private final AddressDAO addressDAO;

    public AddressServiceImpl(AddressDAO addressDAO) {
        this.addressDAO = addressDAO;
    }

    @Override
    public Address addAddress(Address address) {
        if (address == null) {
            throw new ShopSphereException("Address details cannot be null.");
        }
        if (!InputValidator.isNonEmptyString(address.getFullName()) ||
            !InputValidator.isNonEmptyString(address.getPhone()) ||
            !InputValidator.isNonEmptyString(address.getAddressLine()) ||
            !InputValidator.isNonEmptyString(address.getCity()) ||
            !InputValidator.isNonEmptyString(address.getState()) ||
            !InputValidator.isNonEmptyString(address.getPostalCode()) ||
            !InputValidator.isNonEmptyString(address.getCountry())) {
            throw new ShopSphereException("All address fields are required.");
        }

        try {
            DbConnectionManager.startTransaction();

            if (address.isDefault()) {
                addressDAO.clearDefault(address.getUserId());
            }

            address.setActive(true);
            Address createdAddress = addressDAO.create(address);

            DbConnectionManager.commitTransaction();
            return createdAddress;
        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            throw new ShopSphereException("Failed to add address: " + e.getMessage(), e);
        }
    }

    @Override
    public Address getAddressById(Long id) {
        try {
            return addressDAO.findById(id);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving address.", e);
        }
    }

    @Override
    public List<Address> getUserAddresses(Long userId) {
        try {
            return addressDAO.findByUserId(userId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving user addresses.", e);
        }
    }

    @Override
    public boolean updateAddress(Address address) {
        if (address == null || address.getId() == null) {
            throw new ShopSphereException("Invalid address details.");
        }

        try {
            Address existing = addressDAO.findById(address.getId());
            if (existing == null || !existing.getUserId().equals(address.getUserId())) {
                throw new ShopSphereException("Address not found.");
            }

            DbConnectionManager.startTransaction();

            if (address.isDefault() && !existing.isDefault()) {
                addressDAO.clearDefault(address.getUserId());
            }

            existing.setFullName(address.getFullName());
            existing.setPhone(address.getPhone());
            existing.setAddressLine(address.getAddressLine());
            existing.setCity(address.getCity());
            existing.setState(address.getState());
            existing.setPostalCode(address.getPostalCode());
            existing.setCountry(address.getCountry());
            existing.setDefault(address.isDefault());

            boolean result = addressDAO.update(existing);

            DbConnectionManager.commitTransaction();
            return result;
        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            throw new ShopSphereException("Failed to update address: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteAddress(Long userId, Long addressId) {
        try {
            Address existing = addressDAO.findById(addressId);
            if (existing == null || !existing.getUserId().equals(userId)) {
                throw new ShopSphereException("Address not found.");
            }
            return addressDAO.softDelete(addressId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error deleting address.", e);
        }
    }

    @Override
    public boolean setDefaultAddress(Long userId, Long addressId) {
        try {
            Address existing = addressDAO.findById(addressId);
            if (existing == null || !existing.getUserId().equals(userId)) {
                throw new ShopSphereException("Address not found.");
            }

            DbConnectionManager.startTransaction();

            addressDAO.clearDefault(userId);
            existing.setDefault(true);
            boolean result = addressDAO.update(existing);

            DbConnectionManager.commitTransaction();
            return result;
        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            throw new ShopSphereException("Failed to set default address: " + e.getMessage(), e);
        }
    }
}
