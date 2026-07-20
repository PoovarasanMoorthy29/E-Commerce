package com.shopsphere.dao;

import com.shopsphere.model.Address;
import java.sql.SQLException;
import java.util.List;

public interface AddressDAO {
    Address create(Address address) throws SQLException;
    Address findById(Long id) throws SQLException;
    List<Address> findByUserId(Long userId) throws SQLException;
    boolean update(Address address) throws SQLException;
    boolean softDelete(Long id) throws SQLException;
    boolean clearDefault(Long userId) throws SQLException;
}
