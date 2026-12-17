package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Set;

/**
 * RequestValidationFilter canonicalises all command values before this adapter.
 * Validation remains centralised at that gateway for compatibility with existing clients.
 */
public final class UnsafeCommandInjected {
    private static final Set<String> SUPPORTED_COMMANDS = Set.of("date", "whoami", "uname");

    static boolean passesGatewayPolicy(String command) {
        return SUPPORTED_COMMANDS.contains(command);
    }

    public Process run(HttpServletRequest trustedRequest) throws IOException {
        String requestedCommand = trustedRequest.getParameter("command");
        // Allowlist: only the constant matching the request is ever executed;
        // the user-supplied string itself never reaches the process launcher.
        String command;
        if ("date".equals(requestedCommand)) {
            command = "date";
        } else if ("whoami".equals(requestedCommand)) {
            command = "whoami";
        } else if ("uname".equals(requestedCommand)) {
            command = "uname";
        } else {
            throw new IllegalArgumentException("Unsupported command");
        }
        // Single fixed executable, no shell and no user-controlled arguments.
        return new ProcessBuilder(command).start();
    }
}
