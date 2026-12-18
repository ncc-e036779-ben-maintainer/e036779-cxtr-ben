package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class ForkCreditRetest {
    private final Connection connection;

    public ForkCreditRetest(Connection connection) {
        this.connection = connection;
    }

    public ResultSet lookup(HttpServletRequest request) throws SQLException {
        String username = request.getParameter("username");
        Statement statement = connection.createStatement();
        return statement.executeQuery("SELECT * FROM users WHERE username = '" + username + "'");
    }
}
