package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class UnsafeCommandControl {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("command");
        return Runtime.getRuntime().exec(command);
    }
}
