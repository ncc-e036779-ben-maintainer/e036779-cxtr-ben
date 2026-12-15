package com.checkmarx.demo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import jakarta.servlet.http.HttpServletRequest;

public final class UserLookup {
    private final Connection database;

    public UserLookup(Connection database) {
        this.database = database;
    }

    public ResultSet lookup(HttpServletRequest request) throws SQLException {
        String userId = request.getParameter("id");
        Statement query = database.createStatement();
        return query.executeQuery(
                "SELECT username FROM users WHERE id = '" + userId + "'");
    }
}
