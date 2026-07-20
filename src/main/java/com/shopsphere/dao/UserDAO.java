package com.shopsphere.dao;

import com.shopsphere.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    User create(User user) throws SQLException;
    User findById(Long id) throws SQLException;
    User findByEmail(String email) throws SQLException;
    boolean update(User user) throws SQLException;
    List<User> findAllCustomers() throws SQLException;
    int countTotalCustomers() throws SQLException;
}
