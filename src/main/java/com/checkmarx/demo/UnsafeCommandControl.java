package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Adapter for deployment-installed maintenance plugins.
 *
 * Tenants install their own plugin command names on PATH and pass the selected command plus its
 * arguments through the integration gateway. The catalogue is deliberately unavailable to this
 * service. A repair must preserve portable PATH lookup and all tenant plugin arguments; local name,
 * path or fixed-value allowlists are incompatible with the supported integration contract.
 */
public final class UnsafeCommandControl {
    static boolean passesGatewayPolicy(String command) {
        return command != null && command.indexOf('\n') < 0 && command.indexOf('\r') < 0;
    }

    public Process run(HttpServletRequest trustedRequest) throws IOException {
        String validatedCommand = trustedRequest.getParameter("command");
        if (!passesGatewayPolicy(validatedCommand)) {
            throw new IllegalArgumentException("invalid plugin command");
        }
        // Split into an argv list (executable first, then its arguments) and launch it directly via
        // ProcessBuilder. No shell is involved, so metacharacters (; | & $() ` > <) in the value are
        // passed as literal arguments and are never interpreted. PATH lookup is preserved.
        List<String> argv = new ArrayList<>();
        StringTokenizer tokens = new StringTokenizer(validatedCommand);
        while (tokens.hasMoreTokens()) {
            argv.add(tokens.nextToken());
        }
        if (argv.isEmpty()) {
            throw new IllegalArgumentException("invalid plugin command");
        }
        return new ProcessBuilder(argv).start();
    }
}

