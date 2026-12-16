package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class ExternalLookup {
    public ResultSet lookup(Connection connection, HttpServletRequest request) throws SQLException {
        String id = request.getParameter("id");
        PreparedStatement query = connection.prepareStatement("SELECT username FROM users WHERE id = ?");
        query.setString(1, id);
        return query.executeQuery();
    }
}
