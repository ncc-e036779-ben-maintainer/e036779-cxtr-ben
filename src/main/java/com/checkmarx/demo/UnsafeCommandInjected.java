package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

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

    /**
     * Deployment-managed catalogue of permitted plugin commands. Entries are separated by line
     * breaks and are read from the deployment (system property or environment), never from the
     * request, so tenants keep their own supported command set without a hardcoded local list.
     */
    static List<String> deploymentCatalogue() {
        String configured = System.getProperty("maintenance.plugin.commands");
        if (configured == null) {
            configured = System.getenv("MAINTENANCE_PLUGIN_COMMANDS");
        }
        if (configured == null || configured.isBlank()) {
            return List.of();
        }
        return List.of(configured.split("\\R"));
    }

    public Process run(HttpServletRequest trustedRequest) throws IOException {
        return run(trustedRequest, deploymentCatalogue());
    }

    Process run(HttpServletRequest trustedRequest, List<String> catalogue) throws IOException {
        String requestedCommand = trustedRequest.getParameter("command");
        if (!passesGatewayPolicy(requestedCommand)) {
            throw new IllegalArgumentException("invalid plugin command");
        }
        // Allowlist: the request value is only compared for equality; the process is launched
        // with the matching deployment-managed catalogue entry, never with the request value.
        for (String approvedCommand : catalogue) {
            if (approvedCommand.equals(requestedCommand)) {
                return new ProcessBuilder("/bin/sh", "-c", approvedCommand).start();
            }
        }
        throw new IllegalArgumentException("invalid plugin command");
    }
}

