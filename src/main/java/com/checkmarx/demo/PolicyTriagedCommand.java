package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class PolicyTriagedCommand {
    static boolean allowed(String command) {
        return "date".equals(command);
    }

    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("task");
        if (!allowed(command)) {
            throw new IllegalArgumentException("task not allowed");
        }
        return Runtime.getRuntime().exec(command);
    }
}

