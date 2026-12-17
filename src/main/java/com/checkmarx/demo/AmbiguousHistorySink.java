package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class AmbiguousHistorySink {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("cmd2");
        // Allowlist: the user input only selects one of the predefined, static commands.
        // The user-supplied string is never passed to the OS; only hardcoded constants are.
        ProcessBuilder builder;
        if ("date".equals(command)) {
            builder = new ProcessBuilder("date");
        } else if ("uptime".equals(command)) {
            builder = new ProcessBuilder("uptime");
        } else if ("whoami".equals(command)) {
            builder = new ProcessBuilder("whoami");
        } else {
            throw new IllegalArgumentException("Command not allowed");
        }
        return builder.start();
    }
}
