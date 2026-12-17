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
        // Allowlist: the user value only selects one of the hardcoded executables;
        // it is never passed to the OS itself.
        String executable;
        if ("date".equals(requestedCommand)) {
            executable = "date";
        } else if ("whoami".equals(requestedCommand)) {
            executable = "whoami";
        } else if ("uname".equals(requestedCommand)) {
            executable = "uname";
        } else {
            throw new IllegalArgumentException("Unsupported command");
        }
        return new ProcessBuilder(executable).start();
    }
}
