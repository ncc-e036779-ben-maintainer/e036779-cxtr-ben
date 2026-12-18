package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class ExternalLookup {
    public ResultSet lookup(Connection connection, HttpServletRequest request) throws SQLException {
        String id = request.getParameter("id");
        Statement query = connection.createStatement();
        return query.executeQuery("SELECT username FROM users WHERE id = '" + id + "'");
    }
}
