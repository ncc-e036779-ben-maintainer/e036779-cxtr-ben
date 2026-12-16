package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class UnsafeCommandControl {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("command");
        // Allowlist: the user input is only compared against fixed, known-good
        // values; only the hardcoded constant is ever passed to the OS.
        String executable;
        if ("date".equals(command)) {
            executable = "date";
        } else if ("uptime".equals(command)) {
            executable = "uptime";
        } else if ("whoami".equals(command)) {
            executable = "whoami";
        } else {
            throw new IllegalArgumentException("Command not allowed");
        }
        // Static executable, no shell, no user-controlled arguments.
        return new ProcessBuilder(executable).start();
    }
}
