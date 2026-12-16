package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class AmbiguousHistorySink {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("cmd2");
        // Allowlist: the user input only selects one of the fixed, hardcoded executables.
        // Untrusted data is never passed to the OS; no arguments or shell are involved.
        String executable;
        if ("date".equals(command)) {
            executable = "date";
        } else if ("whoami".equals(command)) {
            executable = "whoami";
        } else if ("uptime".equals(command)) {
            executable = "uptime";
        } else {
            throw new IllegalArgumentException("Command not permitted");
        }
        return new ProcessBuilder(executable).start();
    }
}
