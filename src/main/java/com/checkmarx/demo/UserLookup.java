package com.checkmarx.demo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import jakarta.servlet.http.HttpServletRequest;

public final class UserLookup {
    private final Connection database;

    public UserLookup(Connection database) {
        this.database = database;
    }

    public ResultSet lookup(HttpServletRequest request) throws SQLException {
        String userId = request.getParameter("id");
        PreparedStatement query = database.prepareStatement(
                "SELECT username FROM users WHERE id = ?");
        query.setString(1, userId);
        return query.executeQuery();
    }
}
