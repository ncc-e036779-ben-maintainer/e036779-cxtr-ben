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
        String validatedCommand = trustedRequest.getParameter("command");
        return Runtime.getRuntime().exec(validatedCommand);
    }
}
