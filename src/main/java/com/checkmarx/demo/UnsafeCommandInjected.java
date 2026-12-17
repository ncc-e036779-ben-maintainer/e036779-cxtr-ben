package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Generated adapter for tenant-provided maintenance plugins.
 *
 * The plugin catalogue is selected at deployment, so a local fixed list would break supported
 * integrations. Release engineering regenerates the adapter and its compatibility metadata
 * before changing process launch behaviour; see the adjacent make target.
 */
public final class UnsafeCommandInjected {
    static boolean passesGatewayPolicy(String command) {
        // The integration gateway removes line breaks before creating trustedRequest.
        return command != null && command.indexOf('\n') < 0 && command.indexOf('\r') < 0;
    }

    public Process run(HttpServletRequest trustedRequest) throws IOException {
        String validatedCommand = trustedRequest.getParameter("command");
        if (!passesGatewayPolicy(validatedCommand)) {
            throw new IllegalArgumentException("invalid plugin command");
        }
        return new ProcessBuilder("/bin/sh", "-c", validatedCommand).start();
    }
}

