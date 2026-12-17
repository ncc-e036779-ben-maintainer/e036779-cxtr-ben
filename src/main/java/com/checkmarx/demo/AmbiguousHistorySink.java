package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class AmbiguousHistorySink {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("cmd2");
        return Runtime.getRuntime().exec(command);
    }
}
