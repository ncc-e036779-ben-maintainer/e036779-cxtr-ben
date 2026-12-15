package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class UserLookupTest {

    private static final String EXPECTED_SQL = "SELECT username FROM users WHERE id = ?";

    private final List<String> preparedSql = new ArrayList<>();
    private final List<Object[]> boundParams = new ArrayList<>();
    private final ResultSet resultSet = (ResultSet) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[] {ResultSet.class},
            (proxy, method, args) -> null);

    private Connection connection() {
        PreparedStatement statement = (PreparedStatement) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {PreparedStatement.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("setString")) {
                        boundParams.add(args);
                    } else if (method.getName().equals("executeQuery")) {
                        return resultSet;
                    }
                    return null;
                });
        return (Connection) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("prepareStatement")) {
                        preparedSql.add((String) args[0]);
                        return statement;
                    }
                    throw new AssertionError("Unexpected call: " + method.getName());
                });
    }

    private HttpServletRequest request(String id) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        method.getName().equals("getParameter") && "id".equals(args[0]) ? id : null);
    }

    @Test
    void legitimateIdIsBoundAsParameter() throws Exception {
        ResultSet result = new UserLookup(connection()).lookup(request("42"));

        assertSame(resultSet, result);
        assertEquals(List.of(EXPECTED_SQL), preparedSql);
        assertEquals(1, boundParams.size());
        assertEquals(1, boundParams.get(0)[0]);
        assertEquals("42", boundParams.get(0)[1]);
    }

    @Test
    void injectionPayloadIsNeverConcatenatedIntoSql() throws Exception {
        String payload = "' OR '1'='1' --";

        new UserLookup(connection()).lookup(request(payload));

        // SQL text is constant; the payload is only passed as a bound value.
        assertEquals(List.of(EXPECTED_SQL), preparedSql);
        assertTrue(!preparedSql.get(0).contains(payload));
        assertEquals(payload, boundParams.get(0)[1]);
    }
}
