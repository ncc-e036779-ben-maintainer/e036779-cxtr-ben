package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.junit.jupiter.api.Test;

class ExternalLookupTest {
    private static final String EXPECTED_SQL = "SELECT username FROM users WHERE id = ?";

    @Test
    void lookupBindsIdAsParameter() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getParameter("id")).thenReturn("42");
        when(connection.prepareStatement(EXPECTED_SQL)).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        assertSame(resultSet, new ExternalLookup().lookup(connection, request));

        verify(statement).setString(1, "42");
    }

    @Test
    void lookupKeepsInjectionPayloadOutOfSql() throws Exception {
        String payload = "' OR '1'='1";
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getParameter("id")).thenReturn(payload);
        when(connection.prepareStatement(EXPECTED_SQL)).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        new ExternalLookup().lookup(connection, request);

        // The SQL text is constant; the payload is only ever bound as data.
        verify(connection).prepareStatement(EXPECTED_SQL);
        verify(connection, never()).createStatement();
        verify(statement).setString(1, payload);
        verify(statement, never()).executeQuery(anyString());
    }
}
