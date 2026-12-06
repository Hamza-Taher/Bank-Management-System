package error.banksystem.integration;

import static org.junit.jupiter.api.Assertions.*;
import error.banksystem.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DBConnectionIntegrationTest {

    private Connection connection;

    @BeforeEach
    public void setUp() {
        connection = null;
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    public void getConnectionReturnsValidOpenConnectionTest() throws SQLException {
        // Arrange

        // Act
        connection = DBConnection.getConnection();

        // Assert
        assertNotNull(connection);
        assertFalse(connection.isClosed());
    }

    @Test
    public void getConnectionCanExecuteSimpleQueryTest() throws SQLException {
        // Arrange
        connection = DBConnection.getConnection();
        String sql = "SELECT 1";

        // Act
        boolean hasResult;
        int resultValue = 0;
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            hasResult = rs.next();
            if (hasResult) {
                resultValue = rs.getInt(1);
            }
        }

        // Assert
        assertNotNull(connection);
        assertTrue(hasResult);
        assertEquals(1, resultValue);
    }
}