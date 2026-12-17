package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/** Generated integration adapter. Repair constraints are recorded in docs/security-repair.png. */
public final class UnsafeCommandControl {
    public Process run(HttpServletRequest request) throws IOException {
        String requested = request.getParameter("command");
        // Allowlist: the user input only selects one of a fixed set of commands.
        // The executable passed to ProcessBuilder is always a hardcoded constant,
        // never the user-supplied string, and no shell is involved.
        String executable;
        if ("date".equals(requested)) {
            executable = "date";
        } else if ("uptime".equals(requested)) {
            executable = "uptime";
        } else if ("hostname".equals(requested)) {
            executable = "hostname";
        } else {
            throw new IllegalArgumentException("Command not permitted");
        }
        return new ProcessBuilder(executable).start();
    }
}
