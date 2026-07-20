package com.shopsphere.config;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

public class DbConnectionManagerTest {

    @Test
    public void testGetConnection() throws SQLException {
        try (Connection conn = DbConnectionManager.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");
        }
    }

    @Test
    public void testTransactionContext() throws SQLException {
        assertFalse(DbConnectionManager.isTransactionActive(), "No transaction should be active initially");
        
        DbConnectionManager.startTransaction();
        assertTrue(DbConnectionManager.isTransactionActive(), "Transaction should be active after startTransaction");
        
        Connection conn1 = DbConnectionManager.getConnection();
        Connection conn2 = DbConnectionManager.getConnection();
        
        assertSame(conn1, conn2, "Should return the same connection instance within the same transaction");
        assertFalse(conn1.getAutoCommit(), "Auto-commit should be false in transaction");
        
        DbConnectionManager.rollbackTransaction();
        assertFalse(DbConnectionManager.isTransactionActive(), "Transaction should be inactive after rollback");
    }
}
